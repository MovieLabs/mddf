/**
 * Copyright (c) 2026 MovieLabs

 * Permission is hereby granted, free of charge, to any person obtaining
 * a copy of this software and associated documentation files (the
 * "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish,
 * distribute, sublicense, and/or sell copies of the Software, and to
 * permit persons to whom the Software is furnished to do so, subject to
 * the following conditions:
 *
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
 * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.movielabs.mddflib.tests.junit.avails;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.Namespace;
import org.jdom2.filter.Filters;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import com.movielabs.mddf.MddfContext.FILE_FMT;
import com.movielabs.mddflib.avails.validation.AvailValidator;
import com.movielabs.mddflib.avails.xlsx.TemplateWorkBook;
import com.movielabs.mddflib.avails.xml.AvailsSheet.Version;
import com.movielabs.mddflib.avails.xml.streaming.StreamingXmlBuilder;
import com.movielabs.mddflib.logging.LogMgmt;
import com.movielabs.mddflib.testsupport.InstrumentedLogger;
import com.movielabs.mddflib.util.Translator;
import com.movielabs.mddflib.util.xml.MddfTarget;

/**
 * Translation between Avails XML v2.26 and Excel v1.9 (and up-conversion of
 * older XML and Excel to v2.26). Each translated XML document is written to a
 * temp file and validated as v2.26.
 */
public class TranslatorTest extends AvailValidator {

	private static final String RSRC = "./test/resources/avails/";
	private static final String AVAILS_2_26_NS = "http://www.movielabs.com/schema/avails/v2.26/avails";
	private InstrumentedLogger iLog;
	private File tempDir;

	public TranslatorTest() {
		super(true, new InstrumentedLogger());
		iLog = (InstrumentedLogger) loggingMgr;
	}

	@BeforeEach
	public void setUp() throws Exception {
		curFile = null;
		curFileName = null;
		curFileIsValid = true;
		curRootEl = null;
		rootNS = null;
		iLog.clearLog();
		iLog.setPrintToConsole(false);
		iLog.setMinLevel(LogMgmt.LEV_DEBUG);
		tempDir = Files.createTempDirectory("mddf-xlate").toFile();
		// registered first so it is deleted last (deleteOnExit runs in reverse order)
		tempDir.deleteOnExit();
	}

	@AfterEach
	public void tearDown() {
		File[] files = tempDir.listFiles();
		if (files != null) {
			for (File f : files) {
				if (!f.delete()) {
					f.deleteOnExit();
				}
			}
		}
		tempDir.delete();
	}

	// ---------------------------------------------------------------- sheets

	@Test
	public void testSelectDataSheet() {
		assertEquals(2, StreamingXmlBuilder.selectDataSheet(
				Arrays.asList("General Instructions and FAQ", "Data Dictionary", "Avails-TitleList")));
		assertEquals(1, StreamingXmlBuilder
				.selectDataSheet(Arrays.asList("General Instructions and FAQ", "Avails-TitleList", "Lists")));
		assertEquals(0, StreamingXmlBuilder.selectDataSheet(Arrays.asList("Movies", "Notes", "TV")));
		assertEquals(1,
				StreamingXmlBuilder.selectDataSheet(Arrays.asList("General Instructions and FAQ", "Template-Movies")));
		assertEquals(-1, StreamingXmlBuilder.selectDataSheet(Arrays.asList("Instructions", "Data Dictionary")));
	}

	@Test
	public void testAutoSelectSheet_v1_9() {
		Document doc = ingestXlsx("xlsx/Movies_v1.9.xlsx", StreamingXmlBuilder.AUTO_SELECT_SHEET);
		assertTrue(countAvails(doc) > 0);
	}

	// ------------------------------------------------------ supported formats

	@Test
	public void testSupportedTranslations() {
		assertTrue(Translator.supportedTranslations(FILE_FMT.AVAILS_2_26).contains(FILE_FMT.AVAILS_1_9));
		assertTrue(Translator.supportedTranslations(FILE_FMT.AVAILS_2_25).contains(FILE_FMT.AVAILS_2_26));
		assertTrue(Translator.supportedTranslations(FILE_FMT.AVAILS_2_25).contains(FILE_FMT.AVAILS_1_9));
		assertTrue(Translator.supportedTranslations(FILE_FMT.AVAILS_1_9).contains(FILE_FMT.AVAILS_2_26));
		assertTrue(Translator.supportedTranslations(FILE_FMT.AVAILS_2_5).contains(FILE_FMT.AVAILS_2_26));
		assertTrue(Translator.supportedTranslations(FILE_FMT.AVAILS_2_4).contains(FILE_FMT.AVAILS_2_26));
	}

	// --------------------------------------------------------- XML -> Excel

	@Test
	public void testXml2_26ToXlsx1_9() throws IOException {
		MddfTarget src = new MddfTarget(new File(RSRC + "Avails_noErrors_v2.26.xml"), iLog);
		int srcAvails = countAvails(src.getXmlDoc());
		File xlsx = toXlsx(src, "noErrors_v2.26.xlsx");
		assertNoErrors();
		Document reIngested = ingestXlsx(xlsx, StreamingXmlBuilder.AUTO_SELECT_SHEET);
		assertEquals(srcAvails, countAvails(reIngested));
	}

	@Test
	public void testXml2_25ToXlsx1_9() throws IOException {
		MddfTarget src = new MddfTarget(new File(RSRC + "Avails_noErrors_v2.25.xml"), iLog);
		toXlsx(src, "noErrors_v2.25.xlsx");
		assertNoErrors();
	}

	/**
	 * v2.26 content with no Excel v1.9 column produces a warning, and the v2.26
	 * assetProvided value 'subtitle' is carried as 'true'.
	 */
	@Test
	public void testXml2_26FeaturesToXlsx1_9() throws IOException {
		MddfTarget src = new MddfTarget(new File(RSRC + "Avails_features_v2.26.xml"), iLog);
		toXlsx(src, "features_v2.26.xlsx");
		try {
			assertNoErrors();
			assertEquals(1, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	// ----------------------------------------------------------- XML -> XML

	@Test
	public void testXml2_5ToXml2_26() throws IOException {
		MddfTarget src = new MddfTarget(new File(RSRC + "TPT-test_v1.9_v2.5.xml"), iLog);
		File out = toXml2_26(src, "TPT_v2.26.xml");
		assertValid2_26(out);
	}

	@Test
	public void testXml2_4ToXml2_26() throws IOException {
		MddfTarget src = new MddfTarget(new File(RSRC + "Avails_noErrors_v2.4.xml"), iLog);
		File out = toXml2_26(src, "noErrors_v2.4_v2.26.xml");
		assertValid2_26(out);
	}

	@Test
	public void testXml2_25ToXml2_26() throws IOException {
		MddfTarget src = new MddfTarget(new File(RSRC + "Avails_noErrors_v2.25.xml"), iLog);
		File out = toXml2_26(src, "noErrors_v2.25_v2.26.xml");
		assertValid2_26(out);
	}

	// --------------------------------------------------------- Excel -> XML

	@Test
	public void testXlsxMovies1_9ToXml2_26() throws IOException {
		xlsxToValid2_26("xlsx/Movies_v1.9.xlsx");
	}

	@Test
	public void testXlsxTV1_9ToXml2_26() throws IOException {
		xlsxToValid2_26("xlsx/TV_v1.9.xlsx");
	}

	/**
	 * The official EMA v1.9 template (instructions and data-dictionary sheets
	 * first, template version in row 3 of 'Avails-TitleList'), filled with the
	 * rows of Movies_v1.9.xlsx.
	 */
	@Test
	public void testXlsxOfficialTemplate1_9ToXml2_26() throws IOException {
		File out = xlsxToValid2_26("xlsx/EMA_Template_filled_v1.9.xlsx");
		Document fixture = ingestXlsx("xlsx/Movies_v1.9.xlsx", 0);
		assertEquals(countAvails(fixture), countAvails(targetFor(out).getXmlDoc()));
	}

	/**
	 * XML v2.26 to Excel v1.9 and back to XML v2.26.
	 */
	@Test
	public void testRoundTrip2_26() throws IOException {
		MddfTarget src = new MddfTarget(new File(RSRC + "Avails_noErrors_v2.26.xml"), iLog);
		int srcAvails = countAvails(src.getXmlDoc());
		File xlsx = toXlsx(src, "roundTrip.xlsx");
		File out = xlsxToValid2_26(xlsx);
		assertEquals(srcAvails, countAvails(targetFor(out).getXmlDoc()));
	}

	// ---------------------------------------------------------------- helpers

	private File xlsxToValid2_26(String rsrcName) throws IOException {
		return xlsxToValid2_26(new File(RSRC + rsrcName));
	}

	private File xlsxToValid2_26(File xlsx) throws IOException {
		Document doc25 = ingestXlsx(xlsx, StreamingXmlBuilder.AUTO_SELECT_SHEET);
		MddfTarget src = new MddfTarget(doc25, xlsx, iLog);
		File out = toXml2_26(src, xlsx.getName().replace(".xlsx", "_v2.26.xml"));
		assertValid2_26(out);
		return out;
	}

	private Document ingestXlsx(String rsrcName, int sheet) {
		return ingestXlsx(new File(RSRC + rsrcName), sheet);
	}

	private Document ingestXlsx(File xlsx, int sheet) {
		MddfTarget target = new MddfTarget(xlsx, iLog);
		StreamingXmlBuilder bldr = new StreamingXmlBuilder(iLog, Version.V1_9);
		Map<String, Object> results = bldr.convert(target, null, sheet, "JUnit test");
		assertNotNull(results);
		Document doc = (Document) results.get("xml");
		assertNotNull(doc, "no XML produced from " + xlsx.getName());
		return doc;
	}

	private File toXlsx(MddfTarget src, String outName) throws IOException {
		Map<FILE_FMT, Object> results = Translator.translateAvails(src, EnumSet.of(FILE_FMT.AVAILS_1_9), iLog);
		TemplateWorkBook wrkBook = (TemplateWorkBook) results.get(FILE_FMT.AVAILS_1_9);
		if (wrkBook == null) {
			dumpLog();
		}
		assertNotNull(wrkBook, "no workbook produced");
		File out = new File(tempDir, outName);
		wrkBook.export(src, out.getPath());
		assertTrue(out.length() > 0);
		return out;
	}

	private File toXml2_26(MddfTarget src, String outName) throws IOException {
		Map<FILE_FMT, Object> results = Translator.translateAvails(src, EnumSet.of(FILE_FMT.AVAILS_2_26), iLog);
		Document doc = (Document) results.get(FILE_FMT.AVAILS_2_26);
		if (doc == null) {
			dumpLog();
		}
		assertNotNull(doc, "no v2.26 document produced");
		assertEquals(AVAILS_2_26_NS, doc.getRootElement().getNamespaceURI());
		File out = new File(tempDir, outName);
		try (OutputStream os = new FileOutputStream(out)) {
			new XMLOutputter(Format.getPrettyFormat()).output(doc, os);
		}
		return out;
	}

	/**
	 * Target that reads the file through a stream, so no file handle is left open
	 * (MddfTarget(File) keeps one, which blocks deleting the temp file on Windows).
	 */
	private MddfTarget targetFor(File xml) throws IOException {
		return new MddfTarget(xml, new ByteArrayInputStream(Files.readAllBytes(xml.toPath())), iLog, true);
	}

	private void assertValid2_26(File xml) throws IOException {
		iLog.clearLog();
		setUpValidator();
		MddfTarget target = targetFor(xml);
		try {
			process(target, null);
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	private void setUpValidator() {
		curFile = null;
		curFileName = null;
		curFileIsValid = true;
		curRootEl = null;
		rootNS = null;
	}

	private void assertNoErrors() {
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	private static int countAvails(Document doc) {
		Element root = doc.getRootElement();
		Namespace ns = root.getNamespace();
		List<Element> avails = root.getChildren("Avail", ns);
		int cnt = avails.size();
		if (cnt == 0) {
			for (Element el : root.getDescendants(Filters.element("Avail", ns))) {
				cnt++;
			}
		}
		return cnt;
	}

	private void dumpLog() {
		System.out.println("\n === FAILED TEST... dumping log ===");
		iLog.printLog();
		System.out.println(" === End log dump for FAILED TEST ===");
	}
}
