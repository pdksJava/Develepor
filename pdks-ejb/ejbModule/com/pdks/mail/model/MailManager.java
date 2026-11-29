package com.pdks.mail.model;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.MimeUtility;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Logger;
import org.hibernate.Session;
import org.jboss.seam.annotations.In;
import org.jboss.seam.annotations.Name;
import org.jboss.seam.annotations.Transactional;
import org.pdks.entity.ServiceData;
import org.pdks.security.entity.User;
import org.pdks.session.PdksEntityController;
import org.pdks.session.PdksUtil;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import com.google.gson.Gson;
import com.microsoft.aad.adal4j.AuthenticationContext;
import com.microsoft.aad.adal4j.AuthenticationResult;
import com.microsoft.aad.adal4j.ClientCredential;
import com.pdks.webservice.MailFile;
import com.pdks.webservice.MailObject;
import com.pdks.webservice.MailPersonel;
import com.pdks.webservice.MailStatu;
import com.sun.mail.util.MailSSLSocketFactory;

/**
 * @author Hasan Sayar Uygulamadan gönderilecek mailleri oluþturur.
 */

@Name("mailManager")
public class MailManager implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8028850758479494268L;

	public static Logger logger = Logger.getLogger(MailManager.class);

	public static final Integer PORT_RELAY = 25;

	@In(required = false, create = true)
	PdksEntityController pdksEntityController;

	@In(required = false, create = true)
	User authenticatedUser;

	@In(required = false, create = true)
	HashMap<String, String> parameterMap;

	private HashMap<String, String> mailParametreMap;

	private static String oddRenk = "background-color: #ECF4FE;", evenRenk = "background-color: #D5E4FB;", headerRenk = "background-color: #EEE9D1;color: #000; font-size: 10px !important;";

	/**
	 * @param bodyHTML
	 * @return
	 * @throws Exception
	 */
	private String getHmtlString(String bodyHTML) throws Exception {

		StringBuilder sb = new StringBuilder();
		sb.append("<html>");
		sb.append("<head>");
		sb.append("<style>");
		sb.append(".odd {");
		sb.append(oddRenk);
		sb.append("} ");

		sb.append(".even {");
		sb.append(evenRenk);
		sb.append("} ");

		sb.append(".acik {");
		sb.append(oddRenk);
		sb.append("} ");

		sb.append(".koyu {");
		sb.append(evenRenk);
		sb.append("} ");

		sb.append(".true {");
		sb.append(oddRenk);
		sb.append("	white-space: nowrap;");
		sb.append("	width: autostretch;");
		sb.append("} ");

		sb.append(".false {");
		sb.append(evenRenk);
		sb.append("	white-space: nowrap;");
		sb.append("	width: autostretch;");
		sb.append("} ");

		sb.append("table.mars { ");
		sb.append(" width: 100%;");
		sb.append(" margin: 0;");
		sb.append(" padding: 0px;");
		sb.append(" font-size: 1em;");
		sb.append(" background-repeat: no-repeat;");
		sb.append(" list-style-type: none;");
		sb.append("} ");

		sb.append(".table.mars td { ");
		sb.append(" padding: 3px 4px 3px 4px;");
		sb.append("} ");

		sb.append("table.mars thead tr { ");
		sb.append(headerRenk);
		sb.append("} ");

		sb.append("table.mars tr.even { ");
		sb.append(evenRenk);
		sb.append("} ");

		sb.append("table.mars tr.odd { ");
		sb.append(oddRenk);
		sb.append("} ");

		sb.append("table.mars tr.selected { ");
		sb.append(" color: white;");
		sb.append(" background-color: #00ff00;");
		sb.append("} ");

		sb.append("table.mars tr.araToplam { ");
		sb.append(" background-color: #ffff00;");
		sb.append("} ");

		sb.append("table.mars tr.hata { ");
		sb.append(" background: #CC0033;");
		sb.append("} ");

		sb.append("table.mars tr.true { ");
		sb.append(oddRenk);
		sb.append("} ");

		sb.append("table.mars tr.false { ");
		sb.append(evenRenk);
		sb.append("} ");

		sb.append("table.mars th { ");
		sb.append(headerRenk);
		sb.append("} ");

		sb.append("table.mars th.sorted,th.sortable { ");
		sb.append(" background-color: orange;");
		sb.append("} ");

		sb.append("table.mars th a,th a:visited { ");
		sb.append(" color: black;");
		sb.append("} ");

		sb.append("table.mars th a:hover { ");
		sb.append(" text-decoration: underline;");
		sb.append(" color: black;");
		sb.append("} ");

		sb.append("table.mars th.sorted a,th.sortable a { ");
		sb.append(" background-position: right;");
		sb.append(" display: block;");
		sb.append(" width: 100%;");
		sb.append("} ");

		sb.append("</style>");
		sb.append("</head>");
		sb.append("<body>");
		sb.append(bodyHTML);
		sb.append("</body>");
		sb.append("</html>");

		String str = sb.toString();
		sb = null;
		return str;
	}

	/**
	 * @param mailObject
	 * @param port
	 * @param session
	 * @return
	 * @throws Exception
	 */
	public MailStatu mailleriDuzenle(MailObject mailObject, Integer port, Session session) throws Exception {
		if (mailParametreMap == null)
			mailDataOlustur();
		if (port == null)
			port = PORT_RELAY;
		MailStatu mailStatu = new MailStatu();
		String subject = mailObject.getSubject() != null ? PdksUtil.setTurkishStr(mailObject.getSubject()) : null;
		if (subject != null)
			logger.debug(subject + " in " + PdksUtil.getCurrentTimeStampStr());
		StringBuilder sb = new StringBuilder();
		if (!PdksUtil.hasStringValue(mailObject.getSmtpUser()))
			sb.append("Mail user belirtiniz!");
		if (port.equals(PORT_RELAY) == false && !PdksUtil.hasStringValue(mailObject.getSmtpPassword()))
			sb.append("Mail şifre belirtiniz!");
		if (!PdksUtil.hasStringValue(mailObject.getSubject()))
			sb.append("Konu belirtiniz!");
		if (sb.length() > 0)
			mailStatu.setHataMesai(sb.toString());
		else {

			StringBuilder pasifPersonelSB = new StringBuilder();
			String smtpUserName = mailParametreMap.containsKey("smtpUserName") ? (String) mailParametreMap.get("smtpUserName") : "";
			String smtpPassword = mailParametreMap.containsKey("smtpPassword") ? (String) mailParametreMap.get("smtpPassword") : "";
			if (mailObject.getSmtpUser().equals(smtpUserName) && mailObject.getSmtpPassword().equals(smtpPassword)) {
				mailAdresKontrol(mailObject, pasifPersonelSB, session);
				String body = mailObject.getBody();
				if (mailObject.getToList().size() == 1) {
					MailPersonel mailPersonel = mailObject.getToList().get(0);
					if (PdksUtil.hasStringValue(mailPersonel.getAdiSoyadi()) && !body.contains(mailPersonel.getAdiSoyadi()) && body.indexOf("Sayın ") < 0) {
						body = "<P>Sayın " + mailPersonel.getAdiSoyadi() + ",</P>" + body;
						mailObject.setBody(body);
					}
				}
				if (!body.contains("Saygılarımla")) {
					body = body + "<P>Saygılarımla</P>";
					mailObject.setBody(body);
				}
				if (mailObject.getBccList().size() + mailObject.getCcList().size() + mailObject.getToList().size() > 0) {
					mailStatu.setDurum(Boolean.TRUE);
					mailStatu.setHataMesai(pasifPersonelSB.toString());
				} else {
					mailStatu.setHataMesai("Adres giriniz!");
				}

			} else {
				mailStatu.setHataMesai("Smtp bilgileri hatalıdır!");
			}
			pasifPersonelSB = null;
		}
		sb = null;

		if (subject != null)
			logger.debug(subject + " out " + PdksUtil.getCurrentTimeStampStr());
		return mailStatu;

	}

	/**
	 * @param mailObject
	 * @param bccAdresName
	 * @param mailMap
	 */
	public static void addMailAdresBCC(MailObject mailObject, String bccAdresName, HashMap<String, String> mailMap) {
		if (mailObject != null && mailMap.containsKey(bccAdresName)) {
			String bccAdres = (String) mailMap.get(bccAdresName);
			if (bccAdres.indexOf("@") > 1) {
				List<String> list = PdksUtil.getListByString(bccAdres, null);
				for (String email : list) {
					if (email.indexOf("@") > 1 && PdksUtil.isValidEmail(email)) {
						MailPersonel mailPersonel = new MailPersonel();
						mailPersonel.setEPosta(email);
						mailObject.getBccList().add(mailPersonel);
					}

				}
			}
		}
	}

	/**
	 * @param mailObject
	 * @param mailMap
	 * @param sessionDB
	 * @return
	 * @throws Exception
	 */
	public MailStatu ePostaKontrol(MailObject mailObject, HashMap<String, String> mailMap, Session sessionDB) throws Exception {
		MailStatu mailStatu = new MailStatu();
		Properties props = null;
		boolean smtpTLSDurum = false, smtpSSLDurum = false, smtpServerDebug = false;
		try {
			if (mailObject != null) {
				if (mailMap.containsKey("smtpServerDebug"))
					smtpServerDebug = ((String) mailMap.get("smtpServerDebug")).equals("1");
				if (smtpServerDebug)
					logger.info("ePostaGonder in " + PdksUtil.getCurrentTimeStampStr());
				props = new Properties();
				String konu = mailObject.getSubject();
				String mailIcerik = mailObject.getBody(), mailAdresFROM = null;
				if (konu != null && konu.indexOf("  ") >= 0)
					konu = PdksUtil.replaceAllManuel(konu, "  ", " ");
				if (mailIcerik != null && mailIcerik.indexOf("  ") >= 0)
					mailIcerik = PdksUtil.replaceAllManuel(mailIcerik, "  ", " ");
				int port = 587;
				String username = mailObject.getSmtpUser(), password = mailObject.getSmtpPassword(), smtpHostIp = null, smtpTLSProtokol = null;
				if (mailMap.containsKey("smtpTLSProtokol"))
					smtpTLSProtokol = (String) mailMap.get("smtpTLSProtokol");
				if (mailMap.containsKey("smtpHost"))
					smtpHostIp = (String) mailMap.get("smtpHost");
				if (mailMap.containsKey("smtpHostPort"))
					port = Integer.parseInt((String) mailMap.get("smtpHostPort"));
				if (username == null) {
					if (mailMap.containsKey("smtpUserName")) {
						mailAdresFROM = (String) mailMap.get("smtpUserName");
						username = mailAdresFROM;
					}
				} else
					mailAdresFROM = username;
				if (password == null && mailMap.containsKey("smtpPassword"))
					password = mailMap.get("smtpPassword");

				if (mailObject.getSmtpUser() == null && mailMap.containsKey("smtpUserName"))
					username = mailMap.get("smtpUserName");

				if (mailAdresFROM != null && mailMap.containsKey("fromName"))
					mailAdresFROM = "\"" + mailMap.get("fromName") + "\" <" + mailAdresFROM + ">";
				JavaMailSenderImpl sender = new JavaMailSenderImpl();
				sender.setDefaultEncoding("utf-8");
				sender.setHost(smtpHostIp);
				sender.setPort(port);
				if (username != null)
					sender.setUsername(username);
				if (password != null)
					sender.setPassword(password);

				if (mailMap.containsKey("smtpTLSDurum"))
					smtpTLSDurum = ((String) mailMap.get("smtpTLSDurum")).equals("1");
				if (mailMap.containsKey("smtpSSLDurum"))
					smtpSSLDurum = ((String) mailMap.get("smtpSSLDurum")).equals("1");
				props.setProperty("mail.smtp.host", smtpHostIp);
				props.put("mail.smtp.port", port);
				if (mailMap.containsKey("smtpMechanisms"))
					props.put("mail.smtp.auth.smtpMechanisms", (String) mailMap.get("smtpMechanisms"));
				if (username != null) {
					props.setProperty("mail.smtp.user", username);
					props.put("mail.smtp.auth", Boolean.TRUE);
				}
				props.put("mail.smtp.starttls.enable", smtpTLSDurum);
				props.put("mail.smtp.starttls.required", smtpTLSDurum);
				props.put("mail.debug", smtpServerDebug);
				props.setProperty("mail.transport.protocol", "smtp");
				if (port != PORT_RELAY)
					props.put("mail.smtp.socketFactory.port", port);
				if (smtpTLSDurum) {
					if (smtpTLSProtokol != null) {
						props.put("mail.smtp.ssl.protocols", smtpTLSProtokol);
					}
					if (mailMap.containsKey("smtpSslTrust")) {
						// props.put("mail.smtp.ssl.trust", smtpHostIp);
						props.put("mail.smtp.ssl.trust", mailMap.get("smtpSslTrust"));
					}
				}
				if (port != PORT_RELAY && smtpSSLDurum) {
					props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
					props.put("mail.smtp.socketFactory.fallback", String.valueOf(port == PORT_RELAY));
					if (port == 587) {
						MailSSLSocketFactory sf = new MailSSLSocketFactory();
						sf.setTrustAllHosts(true);
						props.put("mail.imap.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
						props.put("mail.imap.ssl.trust", "*");
						props.put("mail.imap.host", smtpHostIp);
						props.put("mail.imap.port", "995");
					}
				}

				javax.mail.Session session = null;
				try {
					if (smtpSSLDurum) {
						if (username != null) {
							if (PdksUtil.hasStringValue(password))
								session = javax.mail.Session.getInstance(props, new GMailAuthenticator(username, password));
							else
								session = javax.mail.Session.getInstance(props);
						}
					}
				} catch (Exception ee) {

				}
				if (session == null)
					if (username != null) {
						if (PdksUtil.hasStringValue(password))
							session = javax.mail.Session.getInstance(props, new GMailAuthenticator(username, password));
						else
							session = javax.mail.Session.getInstance(props);

					}

				if (session != null)
					session.setDebug(smtpServerDebug);
				Transport transport = session.getTransport("smtp");
				transport.connect(smtpHostIp, username, password);
				MimeMessage message = new MimeMessage(session);
				List<String> mailList = new ArrayList<String>();
				message.setRecipients(Message.RecipientType.TO, adresleriDuzenle(mailObject.getToList(), mailList));
				message.setRecipients(Message.RecipientType.CC, adresleriDuzenle(mailObject.getCcList(), mailList));
				message.setRecipients(Message.RecipientType.BCC, adresleriDuzenle(mailObject.getBccList(), mailList));
				if (!mailList.isEmpty()) {
					InternetAddress from = new InternetAddress();
					from.setAddress(username);
					if (mailMap.containsKey("smtpUserName"))
						from.setAddress((String) mailMap.get("smtpUserName"));
					if (mailMap.containsKey("fromName"))
						from.setPersonal((String) mailMap.get("fromName"), "UTF-8");
					message.setFrom(from);
					Multipart mp = new MimeMultipart();
					BodyPart messageBodyPart = new MimeBodyPart();
					messageBodyPart.setContent(getHmtlString(mailIcerik), "text/html; charset=utf-8");
					// messageBodyPart.setText(mailIcerik);
					mp.addBodyPart(messageBodyPart);
					message.setSubject(konu, "UTF-8");
					message.setContent(mp);

					Exception hata = null;
					try {
						String mesajAlan = null;
						if (mailObject.getToList() != null && mailObject.getToList().size() == 1) {
							MailPersonel mailPersonel = mailObject.getToList().get(0);
							mesajAlan = mailPersonel.getAdiSoyadi();
							if (mesajAlan != null && PdksUtil.hasStringValue(mesajAlan) == false)
								mesajAlan = null;

						}
						if (PdksUtil.hasStringValue(mailObject.getBody()))
							Transport.send(message);
						mailStatu.setDurum(true);
						mailStatu.setHataMesai("");
					} catch (Exception e) {
						hata = e;
						try {
							if (e instanceof javax.mail.SendFailedException) {
								javax.mail.SendFailedException se = (javax.mail.SendFailedException) e;
								if (se.getInvalidAddresses() != null) {
									javax.mail.Address[] address = se.getInvalidAddresses();
									for (int i = 0; i < address.length; i++) {
										InternetAddress iad = (InternetAddress) address[i];
										logger.error(konu + " " + iad.getAddress());
									}
									hata = null;
								}

							}
						} catch (Exception e2) {
						}
					}
					if (PdksUtil.hasStringValue(mailObject.getBody()))
						saveLog(mailObject, mailMap, sessionDB);

					if (hata != null) {
						logger.error(konu + " " + hata);
						throw hata;
					}
				} else
					mailStatu.setHataMesai("Mail gönderilecek e-posta yok!");
				if (PdksUtil.hasStringValue(mailStatu.getHataMesai()))
					mailDurumKontrol(mailObject, mailMap, sessionDB, mailStatu);

				mailList = null;

			}
		} catch (Exception e) {
			if (smtpServerDebug)
				logger.error("ePostaGonder error " + e.getMessage() + " " + PdksUtil.getCurrentTimeStampStr());
			Gson gson = new Gson();
			logger.error(e + "\n" + gson.toJson(props));
			e.printStackTrace();
			if (e.toString() != null)
				mailStatu.setHataMesai(PdksUtil.replaceAll(e.toString(), "\n", ""));
			mailDurumKontrol(mailObject, mailMap, sessionDB, mailStatu);
		}
		if (mailStatu.getDurum() == false && mailStatu.getHataMesai() == null)
			mailStatu.setHataMesai("Hata oluştu!");

		return mailStatu;

	}

	/**
	 * @param mailObject
	 * @param mailMap
	 * @param sessionDB
	 * @param mailStatu
	 * @throws Exception
	 */
	private void mailDurumKontrol(MailObject mailObject, HashMap<String, String> mailMap, Session sessionDB, MailStatu mailStatu) throws Exception {
		if (mailMap.containsKey("smtpYedekUserName") && PdksUtil.hasStringValue(mailObject.getBody()) == false) {
			StringBuilder sb = new StringBuilder();
			sb.append("<TABLE><TBODY><TR><TD><B>Host Name</B></TD><TD><B>:</B>" + mailMap.get("smtpHost") + " </TD></TR>");
			sb.append("<TR><TD><B>User Name</B></TD><TD><B>:</B>" + mailMap.get("smtpUserName") + " </TD></TR>");
			sb.append("<TR><TD><B>Hata </B></TD><TD><B>:</B>" + (PdksUtil.hasStringValue(mailStatu.getHataMesai()) ? mailStatu.getHataMesai() : "Hata oluştu!") + " </TD></TR></TBODY></TABLE>");
			mailObject.setBody(sb.toString());
			sb = null;
			List<String> keyList = new ArrayList<String>(mailMap.keySet()), list = new ArrayList<String>();
			for (String key : keyList) {
				if (key.startsWith("smtpYedek")) {
					String value = mailMap.get(key);
					mailMap.remove(key);
					String newKey = PdksUtil.replaceAllManuel(key, "smtpYedek", "smtp");
					list.add(newKey);
					mailMap.put(newKey, value);
				} else if (list.contains(key) == false) {
					if (key.startsWith("smtp"))
						mailMap.remove(key);
				}

			}
			list = null;
			ePostaKontrol(mailObject, mailMap, sessionDB);
		}
	}

	/**
	 * @param mailObject
	 * @return
	 * @throws Exception
	 */
	public MailStatu ePostaGonder(MailObject mailObject, Session sessionDB) throws Exception {
		if (mailParametreMap == null)
			mailDataOlustur();
		Exception ee = null;
		MailStatu mailStatu = new MailStatu();
		Properties props = null;
		boolean smtpTLSDurum = false, smtpSSLDurum = false, smtpServerDebug = false;
		String username = null, password = null, smtpHostIp = null, smtpTLSProtokol = null;

		try {
			if (mailObject != null) {

				if (mailParametreMap.containsKey("smtpServerDebug"))
					smtpServerDebug = ((String) mailParametreMap.get("smtpServerDebug")).equals("1");

				if (smtpServerDebug)
					logger.info("ePostaGonder in " + PdksUtil.getCurrentTimeStampStr());
				props = new Properties();
				String konu = mailObject.getSubject();
				String mailIcerik = mailObject.getBody(), mailAdresFROM = null;
				if (konu != null && konu.indexOf("  ") >= 0)
					konu = PdksUtil.replaceAllManuel(konu, "  ", " ");
				if (mailIcerik != null && mailIcerik.indexOf("  ") >= 0)
					mailIcerik = PdksUtil.replaceAllManuel(mailIcerik, "  ", " ");
				List<File> dosyalar = new ArrayList<File>();
				int port = 587;
				username = mailObject.getSmtpUser();
				password = mailObject.getSmtpPassword();
				if (mailParametreMap.containsKey("smtpTLSProtokol"))
					smtpTLSProtokol = (String) mailParametreMap.get("smtpTLSProtokol");
				if (mailParametreMap.containsKey("smtpHost"))
					smtpHostIp = (String) mailParametreMap.get("smtpHost");
				if (mailParametreMap.containsKey("smtpHostPort"))
					port = Integer.parseInt((String) mailParametreMap.get("smtpHostPort"));
				if (username == null) {
					if (mailParametreMap.containsKey("smtpUserName")) {
						mailAdresFROM = (String) mailParametreMap.get("smtpUserName");
						username = mailAdresFROM;
					}
				} else
					mailAdresFROM = username;
				if (mailAdresFROM != null && mailParametreMap.containsKey("fromName"))
					mailAdresFROM = "\"" + mailParametreMap.get("fromName") + "\" <" + mailAdresFROM + ">";
				JavaMailSenderImpl sender = new JavaMailSenderImpl();
				sender.setDefaultEncoding("utf-8");
				sender.setHost(smtpHostIp);
				sender.setPort(port);
				if (username != null)
					sender.setUsername(username);
				if (PdksUtil.hasStringValue(password))
					sender.setPassword(password);

				if (mailParametreMap.containsKey("smtpTLSDurum"))
					smtpTLSDurum = ((String) mailParametreMap.get("smtpTLSDurum")).equals("1");
				if (mailParametreMap.containsKey("smtpSSLDurum"))
					smtpSSLDurum = ((String) mailParametreMap.get("smtpSSLDurum")).equals("1");
				props.setProperty("mail.smtp.host", smtpHostIp);
				props.put("mail.smtp.port", port);
				if (username != null) {
					props.setProperty("mail.smtp.user", username);
					props.put("mail.smtp.auth", PdksUtil.hasStringValue(password));
				}
				if (mailParametreMap.containsKey("smtpMechanisms")) {
					String token = null;
					try {
						String key = "smtpOffice365";
						if (mailParametreMap.containsKey(key)) {
							token = getAccessToken(mailParametreMap.get(key));
							mailParametreMap.remove(key);
						}

					} catch (Exception e) {
						System.err.println(e);
					}
					if (token != null) {
						password = token;
						props.put("mail.smtp.auth.smtpMechanisms", (String) mailParametreMap.get("smtpMechanisms"));
					} else
						mailParametreMap.put("tekrarGonder", "");
					mailParametreMap.remove("smtpMechanisms");
				}
				props.put("mail.smtp.starttls.enable", smtpTLSDurum);
				props.put("mail.smtp.starttls.required", smtpTLSDurum);
				props.put("mail.debug", smtpServerDebug);
				props.setProperty("mail.transport.protocol", "smtp");
				if (port != PORT_RELAY)
					props.put("mail.smtp.socketFactory.port", port);
				if (smtpTLSDurum) {
					if (smtpTLSProtokol != null) {
						props.put("mail.smtp.ssl.protocols", smtpTLSProtokol);
					}
					if (mailParametreMap.containsKey("smtpSslTrust")) {
						// props.put("mail.smtp.ssl.trust", smtpHostIp);
						props.put("mail.smtp.ssl.trust", mailParametreMap.get("smtpSslTrust"));
					}
				}

				if (port != PORT_RELAY && smtpSSLDurum) {
					props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
					props.put("mail.smtp.socketFactory.fallback", String.valueOf(port == PORT_RELAY));
					if (port == 587) {
						MailSSLSocketFactory sf = new MailSSLSocketFactory();
						sf.setTrustAllHosts(true);
						props.put("mail.imap.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
						props.put("mail.imap.ssl.trust", "*");

					}
					if (mailParametreMap.containsKey("smtpImapPort")) {
						props.put("mail.imap.host", smtpHostIp);
						props.put("mail.imap.port", mailParametreMap.get("smtpImapPort"));
					}
				}

				javax.mail.Session session = null;
				try {
					if (smtpSSLDurum) {
						if (username != null) {
							if (PdksUtil.hasStringValue(password))
								session = javax.mail.Session.getInstance(props, new GMailAuthenticator(username, password));
							else
								session = javax.mail.Session.getInstance(props);
						}
					}
				} catch (Exception exe) {

				}

				if (session == null) {
					if (username != null) {
						if (PdksUtil.hasStringValue(password))
							session = javax.mail.Session.getInstance(props, new GMailAuthenticator(username, password));
						else
							session = javax.mail.Session.getInstance(props);

					}
				}
				if (session != null)
					session.setDebug(smtpServerDebug);
				Transport transport = session.getTransport("smtp");
				transport.connect(smtpHostIp, username, password);
				if (smtpServerDebug)
					logger.info(props);
				MimeMessage message = new MimeMessage(session);
				List<String> mailList = new ArrayList<String>();
				message.setRecipients(Message.RecipientType.TO, adresleriDuzenle(mailObject.getToList(), mailList));
				message.setRecipients(Message.RecipientType.CC, adresleriDuzenle(mailObject.getCcList(), mailList));
				message.setRecipients(Message.RecipientType.BCC, adresleriDuzenle(mailObject.getBccList(), mailList));
				if (!mailList.isEmpty()) {
					InternetAddress from = new InternetAddress();
					from.setAddress(username);
					if (mailParametreMap.containsKey("smtpUserName"))
						from.setAddress((String) mailParametreMap.get("smtpUserName"));
					if (mailParametreMap.containsKey("fromName"))
						from.setPersonal((String) mailParametreMap.get("fromName"), "UTF-8");
					message.setFrom(from);
					Multipart mp = new MimeMultipart();
					BodyPart messageBodyPart = new MimeBodyPart();
					messageBodyPart.setContent(getHmtlString(mailIcerik), "text/html; charset=utf-8");
					// messageBodyPart.setText(mailIcerik);
					mp.addBodyPart(messageBodyPart);
					message.setSubject(konu, "UTF-8");
					message.setContent(mp);
					for (MailFile mailFile : mailObject.getAttachmentFiles()) {
						DataSource fds = null;
						File file = null;
						String fileName = "/tmp/" + (mailFile.getFileName() != null ? mailFile.getFileName() : mailFile.getDisplayName());
						if (mailFile.getFile() != null)
							file = (File) mailFile.getFile();
						else if (mailFile.getIcerik() != null) {
							// String icerikStr = new String(mailFile.getIcerik());
							// file = getFileByInputStream(new ByteArrayInputStream(icerikStr.getBytes(StandardCharsets.UTF_8)), fileName);
							file = getFileByInputStream(new ByteArrayInputStream(mailFile.getIcerik()), fileName);
						}
						if (file != null && file.exists()) {
							fds = new FileDataSource(fileName);
							MimeBodyPart attachFilePart = new MimeBodyPart();
							attachFilePart.setDescription(mailFile.getDisplayName(), "UTF-8");
							attachFilePart.setDataHandler(new DataHandler(fds));
							String dosyaAdi = MimeUtility.encodeText(mailFile.getDisplayName(), "UTF-8", null);
							// String dosyaAdi = PdksUtil.setTurkishStr(mailFile.getDisplayName());
							attachFilePart.setFileName(dosyaAdi);
							mp.addBodyPart(attachFilePart);
							dosyalar.add(file);
						}
					}
					Exception hata = null;
					try {
						String mesajAlan = null;
						if (mailObject.getToList() != null && mailObject.getToList().size() == 1) {
							MailPersonel mailPersonel = mailObject.getToList().get(0);
							mesajAlan = mailPersonel.getAdiSoyadi();
							if (mesajAlan != null && PdksUtil.hasStringValue(mesajAlan) == false)
								mesajAlan = null;

						}
						String aciklama = ((authenticatedUser != null ? authenticatedUser.getAdSoyad() + " " : "") + "\"" + konu + "\" konulu mail " + (mesajAlan != null ? mesajAlan + " " : "")).trim();
						logger.info(aciklama + " gönderiliyor. " + PdksUtil.getCurrentTimeStampStr());
						Transport.send(message);
						mailStatu.setDurum(true);
						mailStatu.setHataMesai("");
						logger.info(aciklama + " gönderildi. " + PdksUtil.getCurrentTimeStampStr());
					} catch (Exception e) {
						hata = e;
						try {
							if (e instanceof javax.mail.SendFailedException) {
								javax.mail.SendFailedException se = (javax.mail.SendFailedException) e;
								if (se.getInvalidAddresses() != null) {
									javax.mail.Address[] address = se.getInvalidAddresses();
									for (int i = 0; i < address.length; i++) {
										InternetAddress iad = (InternetAddress) address[i];
										logger.error(konu + " " + iad.getAddress());
									}
									hata = null;
								}

							}
						} catch (Exception e2) {
						}
					}
					saveLog(mailObject, mailParametreMap, sessionDB);
					for (File file : dosyalar) {
						if (file.exists())
							file.delete();
					}
					if (hata != null) {
						logger.error(konu + " " + hata);
						throw hata;
					}
				} else
					mailStatu.setHataMesai("Mail gönderilecek e-posta yok!");
				mailList = null;

			}
		} catch (Exception e) {
			e.printStackTrace();
			ee = e;

		}
		if (mailStatu.getDurum() == false) {
			if (mailStatu.getHataMesai() == null)
				mailStatu.setHataMesai("Hata oluştu!");
			if (mailParametreMap.containsKey("tekrarGonder") == false) {
				mailParametreMap.put("tekrarGonder", "");
				if (mailParametreMap.containsKey("smtpYedekHost")) {

					String smtpYedekHost = mailParametreMap.get("smtpYedekHost");
					if (smtpHostIp.equals(smtpYedekHost) == false) {
						HashMap<String, String> map1 = new HashMap<String, String>();
						List<String> list = new ArrayList<String>(), keyList = new ArrayList<String>(mailParametreMap.keySet());
						for (String key : keyList) {
							if (key.startsWith("smtpYedek")) {
								String deger = mailParametreMap.get(key);
								String key1 = PdksUtil.replaceAll(key, "smtpYedek", "smtp");
								list.add(key1);
								map1.put(key1, deger);
							} else if (list.contains(key) == false) {
								if (key.startsWith("smtp"))
									mailParametreMap.remove(key);

							}

						}
						keyList = null;
						list = null;
						if (map1.isEmpty() == false) {
							if (map1.containsKey("smtpUserName"))
								mailObject.setSmtpUser(map1.get("smtpUserName"));
							if (map1.containsKey("smtpPassword"))
								mailObject.setSmtpPassword(map1.get("smtpPassword"));
							mailParametreMap.putAll(map1);
						}
						map1 = null;
						mailStatu = ePostaGonder(mailObject, sessionDB);
					}
				} else if (ee != null) {
					if (smtpServerDebug)
						logger.error("ePostaGonder error " + ee.getMessage() + " " + PdksUtil.getCurrentTimeStampStr());
					Gson gson = new Gson();
					logger.error(ee + "\n" + gson.toJson(props));
					ee.printStackTrace();
					if (ee.toString() != null)
						mailStatu.setHataMesai(PdksUtil.replaceAll(ee.toString(), "\n", ""));
				}
			}

		}
		mailParametreMap = null;

		return mailStatu;
	}

	private void mailDataOlustur() {
		mailParametreMap = new HashMap<String, String>();
		mailParametreMap.putAll(parameterMap);
	}

	/**
	 * @param clientId
	 * @param clientSecret
	 * @param tenantId
	 * @return
	 * @throws Exception
	 */
	private String getAccessToken(String parametre) {
		String clientSecret = null, clientId = null, tenantId = null;
		String token = null;
		try {
			List<String> list = parametre != null ? PdksUtil.getListByString(parametre, ",") : new ArrayList<String>();
			HashMap<String, String> veriMap = new HashMap<String, String>();
			for (String string : list) {
				if (string.indexOf("=") < 0)
					continue;
				String[] strings = string.split("=");
				if (strings.length == 2)
					veriMap.put(strings[0].toUpperCase(), strings[1]);

			}
			list = null;

			if (veriMap.containsKey("T"))
				tenantId = veriMap.get("T");
			if (veriMap.containsKey("C"))
				clientId = veriMap.get("C");
			else if (veriMap.containsKey("A"))
				clientId = veriMap.get("A");
			if (veriMap.containsKey("S"))
				clientSecret = veriMap.get("S");
			veriMap = null;
			if (tenantId != null && clientId != null && clientSecret != null) {
				String authority = "https://login.microsoftonline.com/" + tenantId;
				String resource = "https://graph.microsoft.com";
				ExecutorService service = Executors.newFixedThreadPool(1);
				AuthenticationContext context = new AuthenticationContext(authority, false, service);
				ClientCredential credential = new ClientCredential(clientId, clientSecret);
				logger.info(credential.getClientId() + " " + credential.getClientSecret() + "\n" + context.getCorrelationId() + " " + context.getAuthority());
				Future<AuthenticationResult> future = context.acquireToken(resource, credential, null);
				AuthenticationResult result = future.get();
				token = result.getAccessToken();
			}

		} catch (Exception e) {
			logger.error(e);
		}

		return token;

	}

	/**
	 * @param jsonMailStrings
	 * @param object
	 * @param gson
	 * @return
	 */
	private String getJsonObject(String jsonMailStrings, Object object, Gson gson) {
		String str = null;
		if (object != null) {
			if (gson == null)
				gson = new Gson();
			str = PdksUtil.toPrettyFormat(gson.toJson(object));
			HashMap<String, String> map = new HashMap<String, String>();
			if (PdksUtil.hasStringValue(jsonMailStrings)) {
				List<String> list = PdksUtil.getListByString(jsonMailStrings, "|");
				for (String string : list) {
					if (string.indexOf("_") > 0 && string.length() > 2) {
						String[] veri = string.split("_");
						if (veri.length == 2) {
							map.put(veri[0], veri[1]);
						} else if (veri.length == 1)
							map.put(veri[0], " ");
					}
				}
				list = null;
			} else {
				map.put("\\u003c", "<");
				map.put("\\u003e", ">");
				map.put("\\u0026", "&");
				map.put("\\u003d", "=");
				map.put("\\u0027", "'");
			}

			for (String pattern : map.keySet()) {
				if (str.indexOf(pattern) > 0)
					str = PdksUtil.replaceAllManuel(str, pattern, map.get(pattern));
			}
		}
		return str;
	}

	/**
	 * @param mailObject
	 * @param sessionDB
	 */
	@Transactional
	private void saveLog(MailObject mail, HashMap<String, String> map, Session sessionDB) {
		try {
			if (sessionDB != null) {
				MailObject mailObject = (MailObject) mail.clone();
				mailObject.setSmtpPassword("");
				ServiceData serviceData = new ServiceData("ePostaGonder");
				Gson gson = new Gson();
				serviceData.setInputData(mailObject.getSubject());
				if (pdksEntityController != null) {
					try {
						List<MailFile> attachmentFiles = new ArrayList<MailFile>();
						for (MailFile mailFile : mailObject.getAttachmentFiles()) {
							if (mailFile.getIcerik() != null && mailFile.getDisplayName() != null && mailFile.getDisplayName().indexOf(".") > 0) {
								String ext = FilenameUtils.getExtension(mailFile.getDisplayName());
								if (ext != null) {
									MailFile mailFileNew = new MailFile();
									mailFileNew.setDisplayName(mailFile.getDisplayName());
									if (ext.equalsIgnoreCase("txt") || ext.equalsIgnoreCase("xml"))
										mailFileNew.setFile(new String(mailFile.getIcerik()));
									attachmentFiles.add(mailFileNew);
									continue;
								}
							}
							attachmentFiles.add(mailFile);
						}
						if (!attachmentFiles.isEmpty()) {
							mailObject.getAttachmentFiles().clear();
							mailObject.getAttachmentFiles().addAll(attachmentFiles);
						}
						attachmentFiles = null;
						String jsonMailStrings = map.containsKey("jsonMailStrings") ? map.get("jsonMailStrings") : null;
						serviceData.setOutputData(getJsonObject(jsonMailStrings, mailObject, gson));
						pdksEntityController.saveOrUpdate(sessionDB, null, serviceData);
					} catch (Exception ex) {

					}
				} else
					sessionDB.flush();
				gson = null;
			}

		} catch (Exception e) {
			logger.error(e);
		}

	}

	/**
	 * @param initialStream
	 * @param fileName
	 * @return
	 * @throws IOException
	 */
	private File getFileByInputStream(InputStream initialStream, String fileName) throws IOException {
		File targetFile = new File(fileName);
		FileUtils.copyInputStreamToFile(initialStream, targetFile);
		return targetFile;
	}

	/**
	 * @param mailObject
	 * @param pasifPersonelSB
	 * @param session
	 * @throws Exception
	 */
	private void mailAdresKontrol(MailObject mailObject, StringBuilder pasifPersonelSB, Session session) throws Exception {
		if (mailParametreMap.containsKey("bccAdres")) {
			String bccAdres = PdksUtil.isSistemDestekVar() ? (String) mailParametreMap.get("bccAdres") : "";
			if (bccAdres.indexOf("@") > 1) {
				List<String> list = PdksUtil.getListByString(bccAdres, null);
				for (String email : list) {
					if (email.indexOf("@") > 1 && PdksUtil.isValidEmail(email)) {
						MailPersonel mailPersonel = new MailPersonel();
						mailPersonel.setEPosta(email);
						mailObject.getBccList().add(mailPersonel);
					}

				}
			}
		}
		HashMap<String, MailPersonel> mailDataMap = new HashMap<String, MailPersonel>();
		if (mailParametreMap != null) {
			mailListKontrol(mailObject.getToList(), mailDataMap);
			mailListKontrol(mailObject.getCcList(), mailDataMap);
			mailListKontrol(mailObject.getBccList(), mailDataMap);
		}
		if (!mailDataMap.isEmpty()) {
			List<String> list = new ArrayList<String>();
			for (String string : mailDataMap.keySet()) {
				if (string == null || string.indexOf("@") < 1)
					continue;
				if (mailDataMap.size() > 1)
					list.add("'" + string + "'");
				else
					list.add(string);
			}
			TreeMap<String, User> userMap = new TreeMap<String, User>();
			List<User> userList = list.isEmpty() == false ? pdksEntityController.getSQLParamByFieldList(User.TABLE_NAME, User.COLUMN_NAME_EMAIL, list, User.class, session) : new ArrayList<User>();
			List<String> pasifList = new ArrayList<String>();
			if (userList != null)
				for (User user : userList) {
					String mailStr = user.getEmail();
					if (user.isDurum() && user.getPdksPersonel().isCalisiyor())
						userMap.put(mailStr, user);
					else if (!pasifList.contains(mailStr))
						pasifList.add(mailStr);
				}
			if (!userMap.isEmpty()) {
				mailUserListKontrol(mailObject.getToList(), userMap);
				mailUserListKontrol(mailObject.getCcList(), userMap);
				mailUserListKontrol(mailObject.getBccList(), userMap);
			}
			if (!pasifList.isEmpty()) {
				for (Iterator iterator = pasifList.iterator(); iterator.hasNext();) {
					String string = (String) iterator.next();
					if (userMap.containsKey(string))
						iterator.remove();
				}
				if (!pasifList.isEmpty()) {
					pasifListKontrol(mailObject.getToList(), pasifList, pasifPersonelSB);
					pasifListKontrol(mailObject.getCcList(), pasifList, pasifPersonelSB);
					pasifListKontrol(mailObject.getBccList(), pasifList, pasifPersonelSB);
				}
			}
			userList = null;
			list = null;
			pasifList = null;
			userMap = null;
		}
	}

	/**
	 * @param list
	 * @param userMap
	 * @throws Exception
	 */
	private void mailUserListKontrol(List<MailPersonel> list, TreeMap<String, User> userMap) throws Exception {
		for (Iterator iterator = list.iterator(); iterator.hasNext();) {
			MailPersonel mailPersonel = (MailPersonel) iterator.next();
			if (userMap.containsKey(mailPersonel.getEPosta()))
				mailPersonel.setAdiSoyadi(userMap.get(mailPersonel.getEPosta()).getAdSoyad());

		}
	}

	/**
	 * @param list
	 * @param mailMap
	 * @throws Exception
	 */
	private void mailListKontrol(List<MailPersonel> list, HashMap<String, MailPersonel> dataMap) throws Exception {
		if (list != null) {
			for (Iterator iterator = list.iterator(); iterator.hasNext();) {
				MailPersonel mailPersonel = (MailPersonel) iterator.next();
				if (dataMap.containsKey(mailPersonel.getEPosta())) {
					iterator.remove();
				} else
					dataMap.put(mailPersonel.getEPosta(), mailPersonel);
			}

		}

	}

	/**
	 * @param list
	 * @param pasifList
	 * @param sb
	 * @throws Exception
	 */
	private void pasifListKontrol(List<MailPersonel> list, List<String> pasifList, StringBuilder sb) throws Exception {
		if (sb != null && list != null && pasifList != null) {
			for (Iterator iterator = list.iterator(); iterator.hasNext();) {
				MailPersonel mailPersonel = (MailPersonel) iterator.next();
				if (pasifList.contains(mailPersonel.getEPosta())) {
					if (sb.length() > 0)
						sb.append(", ");
					sb.append((PdksUtil.hasStringValue(mailPersonel.getAdiSoyadi()) ? "<" + mailPersonel.getAdiSoyadi().trim() + "> " : "") + mailPersonel.getEPosta());
					iterator.remove();
				}
			}
		}
	}

	/**
	 * @param mailAdresleri
	 * @param mailList
	 * @return
	 * @throws Exception
	 */
	private InternetAddress[] adresleriDuzenle(List<MailPersonel> mailAdresleri, List mailList) throws Exception {
		InternetAddress[] adresler = null;
		if (mailAdresleri != null && !mailAdresleri.isEmpty()) {
			List adreslerList = new ArrayList();
			for (MailPersonel mailUser : mailAdresleri) {
				String email = mailUser.getEPosta();
				if (email.indexOf("@") > 0) {
					try {
						InternetAddress ia = new InternetAddress(email);
						if (PdksUtil.hasStringValue(mailUser.getAdiSoyadi()))
							ia.setPersonal(mailUser.getAdiSoyadi(), "UTF-8");
						adreslerList.add(ia);
						mailList.add(email);
					} catch (Exception e) {
					}

				}
			}
			if (!adreslerList.isEmpty()) {
				adresler = new InternetAddress[adreslerList.size()];
				for (int i = 0; i < adresler.length; i++)
					adresler[i] = (InternetAddress) adreslerList.get(i);
			}
			adreslerList = null;
		}
		return adresler;
	}

	public static String getOddRenk() {
		return oddRenk;
	}

	public static void setOddRenk(String oddRenk) {
		MailManager.oddRenk = oddRenk;
	}

	public static String getEvenRenk() {
		return evenRenk;
	}

	public static void setEvenRenk(String evenRenk) {
		MailManager.evenRenk = evenRenk;
	}

	public static String getHeaderRenk() {
		return headerRenk;
	}

	public static void setHeaderRenk(String headerRenk) {
		MailManager.headerRenk = headerRenk;
	}

}