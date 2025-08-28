package com.deloitte.tms.base.core.extensions.sso.saml2.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class XMLErrorAccumulatorHandler extends DefaultHandler {
	// TODO Not only SAXException, errorXML --> error
	private final Logger LOG = LoggerFactory.getLogger(XMLErrorAccumulatorHandler.class);
	private final List<Exception> errorXML = new ArrayList<Exception>();

	/*** 执行error操作
 * @param e 参数
 * @throws SAXException 当发生SAX相关错误时抛出
 */
	@Override
	public void error(SAXParseException e) throws SAXException {
		errorXML.add(e);
		LOG.debug("ERROR parsing xml: " + (e.getMessage()));
	}

	/*** 执行fatalError操作
 * @param e 参数
 * @throws SAXException 当发生SAX相关错误时抛出
 */
	@Override
	public void fatalError(SAXParseException e) throws SAXException {
		errorXML.add(e);
		LOG.debug("FATALERROR parsing xml: " + (e.getMessage()));
	}

	/*** 执行warning操作
 * @param e 参数
 * @throws SAXException 当发生SAX相关错误时抛出
 */
	@Override
	public void warning(SAXParseException e) throws SAXException {
		errorXML.add(e);
		LOG.debug("WARNING parsing xml: " + (e.getMessage()));
	}

	/*** 获取ErrorXML的值
 * @return 返回List<Exception>类型的列表
 */
	public List<Exception> getErrorXML() {
		return Collections.unmodifiableList(errorXML);
	}

	/*** 执行hasError操作
 * @return 返回布尔值结果
 */
	public boolean hasError() {
		return !errorXML.isEmpty();
	}
}