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
package com.movielabs.mddflib.tests.junit.common;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.jdom2.Namespace;
import org.junit.jupiter.api.Test;

import com.movielabs.mddf.MddfContext;
import com.movielabs.mddf.MddfContext.FILE_FMT;
import com.movielabs.mddflib.util.xml.XmlIngester;

/**
 * Version tables in {@link MddfContext} and the resources each supported
 * version needs.
 */
public class MddfContextTest {

	@Test
	public void testIdentify_2_26() {
		assertEquals(FILE_FMT.AVAILS_2_26, MddfContext.identifyMddfFormat("avails", "2.26"));
		assertEquals(FILE_FMT.MANIFEST_2_26, MddfContext.identifyMddfFormat("manifest", "2.26"));
		assertEquals(FILE_FMT.MDMEC_2_26, MddfContext.identifyMddfFormat("mdmec", "2.26"));
		assertEquals(FILE_FMT.AOD_2_26, MddfContext.identifyMddfFormat("delivery", "2.26"));
	}

	/**
	 * Every 2.26 schema references the 2.26 versions of the others.
	 */
	@Test
	public void testReferencedVersions_2_26() {
		Map<String, String> uses = MddfContext.getReferencedXsdVersions(FILE_FMT.AVAILS_2_26);
		assertEquals("2.26", uses.get("MD"));
		assertEquals("2.26", uses.get("MDMEC"));
		assertEquals("2.26", MddfContext.getReferencedXsdVersions(FILE_FMT.MANIFEST_2_26).get("MD"));
		assertEquals("2.26", MddfContext.getReferencedXsdVersions(FILE_FMT.MDMEC_2_26).get("MD"));
		uses = MddfContext.getReferencedXsdVersions(FILE_FMT.AOD_2_26);
		assertEquals("2.26", uses.get("MD"));
		assertEquals("2.26", uses.get("MANIFEST"));
	}

	/**
	 * Delivery 2.25 references Manifest 2.25 (it was wrongly given as "1.25").
	 */
	@Test
	public void testReferencedVersions_AOD_2_25() {
		assertEquals("2.25", MddfContext.getReferencedXsdVersions(FILE_FMT.AOD_2_25).get("MANIFEST"));
	}

	@Test
	public void testNamespaces_2_26() {
		Map<String, Namespace> avails = MddfContext.getRequiredNamespaces(FILE_FMT.AVAILS_2_26);
		assertEquals("http://www.movielabs.com/schema/avails/v2.26/avails", avails.get("AVAILS").getURI());
		assertEquals("http://www.movielabs.com/schema/mdmec/v2.26", avails.get("MDMEC").getURI());
		assertEquals("http://www.movielabs.com/schema/md/v2.26/md", avails.get("MD").getURI());
		assertEquals("http://www.movielabs.com/schema/manifest/v2.26/manifest",
				MddfContext.getRequiredNamespaces(FILE_FMT.MANIFEST_2_26).get("MANIFEST").getURI());
		assertEquals("http://www.movielabs.com/schema/mdmec/v2.26",
				MddfContext.getRequiredNamespaces(FILE_FMT.MDMEC_2_26).get("MDMEC").getURI());
		assertNotNull(MddfContext.getRequiredNamespaces(FILE_FMT.AOD_2_26).get("AOD"));
	}

	/**
	 * 2.26 is the newest supported version of each standard.
	 */
	@Test
	public void testSupportedVersions() {
		for (String std : new String[] { "CM", "MANIFEST", "MEC", "AVAIL", "AVAIL_E", "AOD" }) {
			assertEquals("2.26", MddfContext.getSupportedVersions(std)[0], std);
		}
	}

	/**
	 * Every XSD, rule file and ratings file that 2.26 validation loads is bundled.
	 */
	@Test
	public void testResources_2_26() {
		String[] rsrcs = { "avails-v2.26.xsd", "delivery-v2.26.xsd", "manifest-v2.26.xsd", "md-v2.26.xsd",
				"mdmec-v2.26.xsd", "CMR_Ratings_" + MddfContext.CUR_RATINGS_VER + ".xml" };
		for (String rsrc : rsrcs) {
			assertNotNull(getClass().getClassLoader().getResource(MddfContext.RSRC_PATH.substring(1) + rsrc), rsrc);
		}
		assertEquals("v2.26", MddfContext.CUR_RATINGS_VER);
		String[][] json = { { "structure_avail", "2.26" }, { "structure_cm", "2.26" },
				{ "structure_manifest", "2.26" }, { "vocab_avail", "2.26" }, { "vocab_cm", "2.26" },
				{ "vocab_digAsset", "2.26" }, { "vocab_manifest", "2.26" }, { "vocab_aod", "2.26" },
				{ "vocab_aod", "2.25" } };
		for (String[] j : json) {
			assertNotNull(XmlIngester.getMddfResource(j[0], j[1]), j[0] + "_v" + j[1]);
		}
	}
}
