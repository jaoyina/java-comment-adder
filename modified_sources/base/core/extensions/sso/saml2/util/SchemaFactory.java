package com.deloitte.tms.base.core.extensions.sso.saml2.util;

import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import java.net.URL;

/**
 * SchemaFactory class of OneLogin's Java Toolkit.
 *
 * A class that read SAML schemas that will be used to validate XMLs of the OneLogin's Java Toolkit 
 */ 
public abstract class SchemaFactory {
	
	private SchemaFactory() {
	      //not called
	}
	
	public static final URL SAML_SCHEMA_METADATA_2_0 = SchemaFactory.class
			.getResource("/schemas/saml-schema-metadata-2.0.xsd");
	public static final URL SAML_SCHEMA_PROTOCOL_2_0 = SchemaFactory.class
			.getResource("/schemas/saml-schema-protocol-2.0.xsd");

	/*** 加载相关数据
 * @param schemaUrl URL地址
 * @return 返回Schema类型的对象
 * @throws SAXException 当发生SAX相关错误时抛出
 */
	public static Schema loadFromUrl(URL schemaUrl) throws SAXException {
		javax.xml.validation.SchemaFactory schemaFactory = javax.xml.validation.SchemaFactory.newInstance("http://www.w3.org/2001/XMLSchema");
		schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
		schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		return schemaFactory.newSchema(schemaUrl);
	}
}