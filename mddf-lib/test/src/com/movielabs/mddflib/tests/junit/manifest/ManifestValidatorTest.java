/**
 * Copyright (c) 2017 MovieLabs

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
package com.movielabs.mddflib.tests.junit.manifest;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Set;

import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import static org.junit.jupiter.api.Assertions.*;

import com.movielabs.mddflib.logging.LogMgmt;
import com.movielabs.mddflib.manifest.validation.ManifestValidator;
import com.movielabs.mddflib.testsupport.InstrumentedLogger;
import com.movielabs.mddflib.util.xml.MddfTarget;

/**
 * @author L. Levin, Critical Architectures LLC
 *
 */
public class ManifestValidatorTest extends ManifestValidator {

	private static String rsrcPath = "./test/resources/manifest/";
	private InstrumentedLogger iLog;

	public ManifestValidatorTest() {
		super(true, new InstrumentedLogger());
		iLog = (InstrumentedLogger) loggingMgr;
	}

	/**
	 * @throws java.lang.Exception
	 */
	@BeforeAll
	public static void setUpBeforeClass() throws Exception {
	}

	/**
	 * @throws java.lang.Exception
	 */
	@BeforeEach
	public void setUp() throws Exception {
		curFile = null;
		curFileName = null;
		curFileIsValid = true;
		curRootEl = null;
		rootNS = null;
		iLog.clearLog();
		setValidateReferencedMecs(true);
		iLog.setPrintToConsole(false);
		iLog.setMinLevel(iLog.LEV_DEBUG);
	}

	@AfterEach
	public void tearDown() {
	}

	/**
	 * @param string
	 */
	protected MddfTarget initialize(String testFileName) {
		String srcFilePath = rsrcPath + testFileName;
		File srcFile = new File(srcFilePath);
		if (!srcFile.exists()) {
			throw new MissingResourceException("Missing test artifact " + srcFilePath, "File", srcFilePath);
		}
		MddfTarget target = new MddfTarget(srcFile, iLog);
		return target;
	}

	/**
	 * @throws JDOMException
	 * @throws IOException
	 * 
	 */
	@Test
	public void testV16noErrors() throws IOException, JDOMException {
		MddfTarget target = initialize("MMM_v1.6_base.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * @throws JDOMException
	 * @throws IOException
	 * 
	 */
	@Test
	public void testV16withErrors() throws IOException, JDOMException {
		MddfTarget target = initialize("MMM_v1.6_errors.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(5, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(2, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(1, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * @throws JDOMException
	 * @throws IOException
	 * 
	 */
	@Test
	public void testV17noErrors() throws IOException, JDOMException {
		MddfTarget target = initialize("MMM_v1.7_base.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * @throws JDOMException
	 * @throws IOException
	 * 
	 */
	@Test
	public void testV17withErrors() throws IOException, JDOMException {
		MddfTarget target = initialize("MMM_v1.7_errors.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(11, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(4, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	@Test
	public void testFull1_v1_6() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v1.6_A.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			/*
			 * WIP:
			 */
//		assertEquals(3, iLog.getCountForLevel(LogMgmt.LEV_WARN));
//		assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	@Test
	public void testFull1_v1_7() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v1.7_A.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			/*
			 * WIP:
			 */
//		assertEquals(3, iLog.getCountForLevel(LogMgmt.LEV_WARN));
//		assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	@Test
	public void testFull1_v1_8() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v1.8_A.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			/*
			 * WIP:
			 */
//		assertEquals(3, iLog.getCountForLevel(LogMgmt.LEV_WARN));
//		assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	@Test
	public void testFull1_v1_8_1() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v1.8.1_A.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			/*
			 * WIP:
			 */
//		assertEquals(3, iLog.getCountForLevel(LogMgmt.LEV_WARN));
//		assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * @throws JDOMException
	 * @throws IOException
	 * 
	 */
	@Test
	public void testV111noErrors() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v1.11/Manifest_v1.11_base.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * @throws JDOMException
	 * @throws IOException
	 * 
	 */
	@Test
	public void testV111withErrors() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v1.11/Manifest_v1.11_errors.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(13, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(1, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}
	
	/**
	 * @throws JDOMException
	 * @throws IOException
	 * 
	 */
	@Test
	public void testV111LocalInfoErrors() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v1.11/Manifest_v1.11_LocalizedInfoErrors.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(4, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(6, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}
	
	/**
	 * @throws JDOMException
	 * @throws IOException
	 * 
	 */
	@Test
	public void testV113noErrors() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v1.13/Manifest_v1.13_base.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(1, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}
	
	// @Test
	public void testMEC_Usage() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_w_MEC_v1.6.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(1, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			Map<String, List<Element>> foo = getSupportingRsrcLocations();
			Set<String> bar = foo.keySet();
			int supportingXmlCnt = 0;
			for (String path : bar) {
				if (path.endsWith("xml")) {
					supportingXmlCnt++;
				}
			}
			assertEquals(1, supportingXmlCnt);
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}
	

	// ======== MDDF 2.26 ========

	/**
	 * Published 2.26 VEEP manifest (Image/Encoding corrected to image/jpeg) with its referenced MEC.
	 */
	@Test
	public void testMmcExample_missingMecs() throws IOException, JDOMException {
		/*
		 * movielabs.com MMC example; its two referenced MEC files (./resources/...)
		 * are not alongside it, which is an error when referenced MECs are validated.
		 */
		MddfTarget target = initialize("../mmc/MMC_Example1_simple.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(2, iLog.getCountForLevel(LogMgmt.LEV_ERR));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	@Test
	public void testMmcExample_referencedMecsNotValidated() throws IOException, JDOMException {
		/* single-file validation (online validator): references become notices */
		setValidateReferencedMecs(false);
		MddfTarget target = initialize("../mmc/MMC_Example1_simple.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(2, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	@Test
	public void testReferencedMecNotValidated_2_26() throws IOException, JDOMException {
		/* the referenced MEC exists, but is skipped when the option is off */
		setValidateReferencedMecs(false);
		MddfTarget target = initialize("Manifest_v2.26/VEEP_Season5_E5_manifest.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(1, iLog.getCountForLevel(LogMgmt.LEV_NOTICE));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	@Test
	public void testNoErrors_2_26() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v2.26/VEEP_Season5_E5_manifest.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_WARN));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * Same manifest as 2.25: 2.25 must still validate.
	 */
	@Test
	public void testNoErrors_2_25() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v2.25/VEEP_Season5_E5_manifest.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_WARN));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * Type3D 'half-left-right' (new in 2.26) is accepted; subtitle WPS is deprecated (warning).
	 */
	@Test
	public void testFeatures_2_26() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v2.26/Manifest_features_v2.26.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(1, iLog.getCountForLevel(LogMgmt.LEV_WARN));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * Type3D 'half-left-right' is not a 2.25 value.
	 */
	@Test
	public void testType3D_2_25() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v2.25/Manifest_features_v2.25.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(1, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_WARN));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * File Manifest using FileDate.
	 */
	@Test
	public void testFileManifest_FileDate_2_26() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v2.26/FileManifest_FileDate_v2.26.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_WARN));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	/**
	 * File Manifest using the deprecated FiileDate (warning).
	 */
	@Test
	public void testFileManifest_FiileDate_2_26() throws IOException, JDOMException {
		MddfTarget target = initialize("Manifest_v2.26/FileManifest_FiileDate_v2.26.xml");
		execute(target);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(1, iLog.getCountForLevel(LogMgmt.LEV_WARN));
		} catch (AssertionFailedError e) {
			dumpLog();
			throw e;
		}
	}

	protected void execute(MddfTarget target) throws IOException, JDOMException {
		iLog.setPrintToConsole(false);
		iLog.setMinLevel(iLog.LEV_DEBUG);
		iLog.log(iLog.LEV_INFO, iLog.TAG_N_A, "*** Testing with file " + target.getSrcFile().getCanonicalPath(), null,
				"JUnit");
		super.process(target);
		iLog.log(iLog.LEV_INFO, iLog.TAG_N_A, "*** Test completed", null, "JUnit");
		iLog.setPrintToConsole(false);
	}

	private void dumpLog() {
		System.out.println("\n\n === FAILED TEST... dumping log ===");
		iLog.printLog();
		System.out.println(" === End log dump for FAILED TEST ===");
	}
}
