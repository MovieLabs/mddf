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
package com.movielabs.mddflib.tests.junit.delivery;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import com.movielabs.mddflib.delivery.AodValidator;
import com.movielabs.mddflib.logging.LogMgmt;
import com.movielabs.mddflib.testsupport.InstrumentedLogger;
import com.movielabs.mddflib.util.xml.MddfTarget;

/**
 * Asset Ordering and Delivery (AOD) validation for v2.25 and v2.26.
 * <p>
 * Named <tt>*Test</tt> so that the Surefire default includes pick it up (the
 * older <tt>AodValidationTests</tt> does not match them and is not run by
 * <tt>mvn test</tt>). The 2.26 files are the published examples from
 * docs.movielabs.com/md/delivery/examples/.
 */
public class AodValidatorTest {

	private static final String MODULE_ID = "AodValidatorTest";
	private static String rsrcPath = "./test/resources/delivery/";
	private InstrumentedLogger iLog;

	@BeforeEach
	void setUp() throws Exception {
		iLog = new InstrumentedLogger();
		iLog.setPrintToConsole(false);
		iLog.setMinLevel(LogMgmt.LEV_DEBUG);
	}

	@Test
	public void testAssetAvailability_2_26() {
		assertCounts("AssetAvailability_no-errors_v2.26.xml", true, 0, 0);
	}

	@Test
	public void testAssetOrder_2_26() {
		assertCounts("AssetOrder_no-errors_v2.26.xml", true, 0, 0);
	}

	@Test
	public void testProductStatus_2_26() {
		assertCounts("ProductStatus_no-errors_v2.26.xml", true, 0, 0);
	}

	/**
	 * 'transmitted' is a Delivery 2.26 StatusCode.
	 */
	@Test
	public void testStatusTransmitted_2_26() {
		assertCounts("AssetAvailability_transmitted_v2.26.xml", true, 0, 0);
	}

	/**
	 * An unknown StatusCode is an error. Before 2.26 the AOD vocab checks matched
	 * nothing for any version after 1.1, so this passed silently.
	 */
	@Test
	public void testBadStatus_2_26() {
		assertCounts("AssetAvailability_badStatus_v2.26.xml", false, 1, 0);
	}

	/**
	 * 2.25 shipped without vocab_aod_v2.25.json, so every 2.25 AOD file failed
	 * with a missing-resource FATAL.
	 */
	@Test
	public void testAssetAvailability_2_25() {
		assertCounts("AssetAvailability_no-errors_v2.25.xml", true, 0, 0);
	}

	@Test
	public void testBadStatus_2_25() {
		assertCounts("AssetAvailability_badStatus_v2.25.xml", false, 1, 0);
	}

	private void assertCounts(String fileName, boolean expectValid, int errors, int warnings) {
		boolean valid = validateFile(fileName);
		try {
			assertEquals(0, iLog.getCountForLevel(LogMgmt.LEV_FATAL));
			assertEquals(errors, iLog.getCountForLevel(LogMgmt.LEV_ERR));
			assertEquals(warnings, iLog.getCountForLevel(LogMgmt.LEV_WARN));
			assertEquals(expectValid, valid);
		} catch (AssertionFailedError e) {
			System.out.println("\n === FAILED TEST (" + fileName + ")... dumping log ===");
			iLog.printLog();
			System.out.println(" === End log dump for FAILED TEST ===");
			throw e;
		}
	}

	private boolean validateFile(String fileName) {
		String srcFilePath = rsrcPath + fileName;
		File srcFile = new File(srcFilePath);
		assertTrue(srcFile.canRead(), "Missing test artifact " + srcFilePath);
		MddfTarget target = new MddfTarget(srcFile, iLog);
		iLog.pushFileContext(target);
		AodValidator validator = new AodValidator(true, iLog);
		try {
			return validator.process(target);
		} catch (Exception e) {
			iLog.log(LogMgmt.LEV_FATAL, LogMgmt.TAG_ACTION, e.getLocalizedMessage(), target, MODULE_ID);
			e.printStackTrace();
			return false;
		}
	}
}
