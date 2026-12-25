package org.pdks.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import org.apache.log4j.Logger;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.pdks.enums.PersonelDurumTipi;
import org.pdks.enums.PuantajKatSayiTipi;
import org.pdks.security.entity.User;
import org.pdks.session.PdksUtil;

@Entity(name = VardiyaGun.TABLE_NAME)
@Table(uniqueConstraints = { @UniqueConstraint(columnNames = { VardiyaGun.COLUMN_NAME_VARDIYA_TARIHI, VardiyaGun.COLUMN_NAME_PERSONEL }) })
public class VardiyaGun extends BaseObject {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4533512377234713436L;
	static Logger logger = Logger.getLogger(VardiyaGun.class);

	public static final String TABLE_NAME = "VARDIYA_GUN";
	public static final String VIEW_NAME = "VARDIYA_GUN_SAAT_VIEW";

	public static final String COLUMN_NAME_PERSONEL = "PERSONEL_ID";
	public static final String COLUMN_NAME_VARDIYA_TARIHI = "VARDIYA_TARIHI";
	public static final String COLUMN_NAME_VARDIYA = "VARDIYA_ID";
	public static final String COLUMN_NAME_VARDIYA_SAAT = "VARDIYA_SAAT_ID";
	public static final String COLUMN_NAME_VARDIYA_ACIKLAMA = "VARDIYA_ACIKLAMA";
	public static final String COLUMN_NAME_PERSONEL_NO = "PERSONEL_NO";
	public static final String COLUMN_NAME_VERSION = "VERSION";
	public static final String COLUMN_NAME_ONAYLI = "ONAYLI";

	public static final String STYLE_CLASS_NORMAL_CALISMA = "calismaAylik";
	public static final String STYLE_CLASS_NORMAL_CALISMA_EVEN = "calismaAylikEven";
	public static final String STYLE_CLASS_OZEL_ISTEK = "ozelIstekAylik";
	public static final String STYLE_CLASS_OFF = "off";
	public static final String STYLE_CLASS_EGITIM = "ozelIstekEgitim";
	public static final String STYLE_CLASS_IZIN = "izinAylik";
	public static final String STYLE_CLASS_ICAP = "icapAylik";
	public static final String STYLE_CLASS_HAFTA_TATIL = "tatilAylik";
	public static final String STYLE_CLASS_DIGER_AY = "digerAy";
	public static final String STYLE_CLASS_ODD = "acik";
	public static final String STYLE_CLASS_EVEN = "koyu";
	public static final String STYLE_CLASS_HATA = "hata";
	public static boolean haftaTatilDurum;
	private static Date saniyeYuvarlaZaman;

	private Personel personel;
	private Vardiya vardiya, islemVardiya, oncekiVardiya, sonrakiVardiya, yeniVardiya, eskiVardiya;
	private Integer offFazlaMesaiBasDakika, haftaTatiliFazlaMesaiBasDakika;
	private Date vardiyaDate;
	private VardiyaGorev vardiyaGorev;
	private VardiyaSaat vardiyaSaat, vardiyaSaatDB;
	private ArrayList<HareketKGS> hareketler, gecerliHareketler, girisHareketleri, cikisHareketleri, yemekHareketleri, gecersizHareketler, sonrakiGunHareketler;
	private ArrayList<HareketKGS> argeHareketler, argeGirisHareketleri, argeCikisHareketleri;
	private ArrayList<PersonelIzin> izinler;
	private List<PersonelFazlaMesai> fazlaMesailer, hataliFazlaMesailer;
	private ArrayList<Vardiya> vardiyalar;
	private VardiyaGun oncekiVardiyaGun, sonrakiVardiyaGun;
	private int beklemeSuresi = 6;
	private Double calismaSuaSaati = PersonelDenklestirme.getCalismaSaatiSua(), dgsSuresi = 0.0d, resmiTatilKanunenEklenenSure = 0.0d, icapciMesaiSaat = 0d;
	private Boolean izinHaftaTatilDurum, ayinIlkGunu, argeGun;
	private boolean hareketHatali = Boolean.FALSE, planHareketEkle = Boolean.TRUE, kullaniciYetkili = Boolean.TRUE, zamanGuncelle = Boolean.TRUE, zamanGelmedi = Boolean.FALSE;
	private boolean fazlaMesaiTalepOnayliDurum = Boolean.FALSE, fazlaMesaiTalepDurum = Boolean.FALSE, ayarlamaBitti = false, bayramAyir = false;

	private double calismaSuresi = 0, normalSure = 0, resmiTatilSure = 0, ucretiOdenenFazlaMesaiSaat = 0, haftaTatilDigerSure = 0, gecenAyResmiTatilSure = 0, aksamKatSayisi = 0d, aksamVardiyaSaatSayisi = 0d;
	private double calisilmayanAksamSure = 0, fazlaMesaiSure = 0, bayramCalismaSuresi = 0, haftaCalismaSuresi = 0d, yasalMaxSure = 11.0d;
	private Integer basSaat, basDakika, bitSaat, bitDakika;
	private String tdClass = "", style = "", manuelGirisHTML = "", vardiyaKisaAciklama, personelNo, vardiyaDateStr, donemStr;
	private Tatil tatil;
	private PersonelIzin izin;
	private VardiyaSablonu vardiyaSablonu;
	private HashMap<Integer, BigDecimal> katSayiMap;
	private boolean bitmemisGun = Boolean.TRUE, islendi = Boolean.FALSE, ayrikHareketVar = Boolean.FALSE, gebeMi = false, sutIzniVar = false;
	private int yarimYuvarla = PdksUtil.getYarimYuvarlaLast(), fazlaMesaiYuvarla = PdksUtil.getYarimYuvarlaLast();
	private HareketKGS ilkGiris, sonCikis;
	private boolean ayinGunu = Boolean.TRUE, onayli = Boolean.TRUE, fiiliHesapla = Boolean.FALSE, gecmisHataliDurum = Boolean.FALSE, hataliDurum = Boolean.FALSE, cihazZamanSaniyeSifirla = Boolean.FALSE, donemAcik = Boolean.TRUE;
	private List<String> linkAdresler;
	private HashMap<String, Personel> gorevliPersonelMap;
	private CalismaModeli calismaModeli = null;
	private Boolean fazlaMesaiOnayla, vardiyaOnayli = Boolean.TRUE;
	private Integer version = 0;
	private List<FazlaMesaiTalep> fazlaMesaiTalepler;
	private List<YemekIzin> yemekList;
	private HashMap<PersonelDurumTipi, PersonelDonemselDurum> donemselDurumMap = new HashMap<PersonelDurumTipi, PersonelDonemselDurum>();

	// private PersonelDonemselDurum sutIzniPersonelDonemselDurum, gebePersonelDonemselDurum, isAramaPersonelDonemselDurum;

	public VardiyaGun() {
		super();

	}

	/**
	 * @param xPersonel
	 * @param xVardiya
	 * @param xVardiyaDate
	 */
	public VardiyaGun(Personel xPersonel, Vardiya xVardiya, Date xVardiyaDate) {
		super();
		this.setPersonel(xPersonel);
		this.setVardiya(xVardiya);
		this.setVardiyaDate(xVardiyaDate);
		if (xVardiya != null && xVardiya.getKatSayiMap() != null)
			this.katSayiMap = xVardiya.getKatSayiMap();

		if (xVardiya != null)
			this.durum = !xVardiya.isCalisma();
	}

	// @Version
	@Column(name = COLUMN_NAME_VERSION)
	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer value) {
		this.version = value;
	}

	@Column(name = COLUMN_NAME_ONAYLI)
	public Boolean getVardiyaOnayli() {
		return vardiyaOnayli;
	}

	public void setVardiyaOnayli(Boolean value) {
		if (value == null || value.booleanValue()) {
			if (PdksUtil.isBooleanDegisti(vardiyaOnayli, value)) {
				boolean guncel = PdksUtil.isIntegerDegisti(this.version, 0);
				if (guncel && this.degisti == false) {
					this.version = 0;

				}
				this.degisti = true;
			}
		}
		this.vardiyaOnayli = value;
	}

	@ManyToOne(cascade = CascadeType.REFRESH)
	@JoinColumn(name = COLUMN_NAME_PERSONEL, nullable = false)
	@Fetch(FetchMode.JOIN)
	public Personel getPersonel() {
		return personel;
	}

	public void setPersonel(Personel personel) {
		if (personel != null) {
			setVardiyaSablonu(personel.getSablon());
			setCalismaModeli(personel.getCalismaModeli());
		}
		this.personel = personel;
	}

	@ManyToOne(cascade = CascadeType.REFRESH)
	@JoinColumn(name = COLUMN_NAME_VARDIYA, nullable = false)
	@Fetch(FetchMode.JOIN)
	public Vardiya getVardiya() {
		return vardiya;
	}

	public void setVardiya(Vardiya value) {
		Long oldId = eskiVardiya != null && eskiVardiya.getId() != null ? eskiVardiya.getId() : 0l;
		if (value != null && value.getId() != null)
			value.setIslemVardiyaGun(this);

		if (this.isGuncellendi() == false) {
			Long newId = value != null && value.getId() != null ? value.getId() : 0l;
			this.guncellendi = PdksUtil.isLongDegisti(oldId, newId);
		}

		this.vardiya = value;
	}

	@ManyToOne(cascade = CascadeType.REFRESH)
	@JoinColumn(name = COLUMN_NAME_VARDIYA_SAAT)
	@Fetch(FetchMode.JOIN)
	public VardiyaSaat getVardiyaSaat() {
		return vardiyaSaat;
	}

	public void setVardiyaSaat(VardiyaSaat value) {
		this.vardiyaSaat = value;
		this.setIcapciMesaiSaat(0.0d);
		this.setResmiTatilSure(0.0d);
		this.setAksamVardiyaSaatSayisi(0.0d);
		this.setResmiTatilKanunenEklenenSure(0.0d);
		if (value != null) {
			if (this.vardiyaSaatDB == null) {
				value.setIcapciMesaiSaat(0.0d);
				value.setResmiTatilSure(0.0d);
				value.setResmiTatilKanunenEklenenSure(0.0d);
				VardiyaEkSaat ekSaat = value.getEkSaat();
				this.setNormalSure(value.getNormalSure());
				this.setCalismaSuresi(value.getCalismaSuresi());
				this.setDgsSuresi(value.getDgsSuresi() != null ? value.getDgsSuresi() : 0.0D);
				if (ekSaat != null) {
					this.setAksamVardiyaSaatSayisi(ekSaat.getAksamVardiyaSaatSayisi());
					value.setAksamVardiyaSaatSayisi(ekSaat.getAksamVardiyaSaatSayisi());
					this.setResmiTatilSure(ekSaat.getResmiTatilSure());
					value.setResmiTatilSure(ekSaat.getResmiTatilSure());
					if (ekSaat.getResmiTatilKanunenEklenenSure() != null) {
						this.setResmiTatilKanunenEklenenSure(ekSaat.getResmiTatilKanunenEklenenSure().doubleValue());
						value.setResmiTatilKanunenEklenenSure(ekSaat.getResmiTatilKanunenEklenenSure().doubleValue());
					}
					if (ekSaat.getIcapciMesaiSaat() != null) {
						this.setIcapciMesaiSaat(ekSaat.getIcapciMesaiSaat().doubleValue());
						value.setIcapciMesaiSaat(ekSaat.getIcapciMesaiSaat().doubleValue());
					}

				}
				value.setVg(this);
				this.setVardiyaSaatDB((VardiyaSaat) value.clone());
			}
		}

	}

	@Column(name = COLUMN_NAME_VARDIYA_ACIKLAMA, insertable = false, updatable = false)
	public String getVardiyaKisaAciklama() {
		return vardiyaKisaAciklama;
	}

	public void setVardiyaKisaAciklama(String vardiyaKisaAciklama) {
		this.vardiyaKisaAciklama = vardiyaKisaAciklama;
	}

	@Column(name = COLUMN_NAME_PERSONEL_NO, insertable = false, updatable = false)
	public String getPersonelNo() {
		return personelNo;
	}

	public void setPersonelNo(String personelNo) {
		this.personelNo = personelNo;
	}

	@Transient
	public Integer getBasSaat() {
		return basSaat;
	}

	public void setBasSaat(Integer basSaat) {
		this.basSaat = basSaat;
	}

	@Transient
	public Integer getBasDakika() {
		return basDakika;
	}

	public void setBasDakika(Integer basDakika) {
		this.basDakika = basDakika;
	}

	@Transient
	public Integer getBitSaat() {
		return bitSaat;
	}

	public void setBitSaat(Integer bitSaat) {
		this.bitSaat = bitSaat;
	}

	@Transient
	public Integer getBitDakika() {
		return bitDakika;
	}

	public void setBitDakika(Integer bitDakika) {
		this.bitDakika = bitDakika;
	}

	@Temporal(value = TemporalType.DATE)
	@Column(name = COLUMN_NAME_VARDIYA_TARIHI, nullable = false)
	public Date getVardiyaDate() {
		if (vardiyaDateStr != null && ayinIlkGunu == null)
			ayinIlkGunu = vardiyaDateStr.endsWith("01");
		return vardiyaDate;
	}

	@Transient
	public String getVardiyaDateStr() {
		if (vardiyaDateStr == null)
			vardiyaDateStr = vardiyaDate != null ? PdksUtil.convertToDateString(vardiyaDate, "yyyyMMdd") : "";
		return vardiyaDateStr;

	}

	public void setVardiyaDateStr(String vardiyaDateStr) {
		this.vardiyaDateStr = vardiyaDateStr;
	}

	@Transient
	public String getHeaderClass() {
		String str = "calismaGun";
		if (tatil != null)
			str = tatil.isYarimGunMu() ? "arife" : "bayram";
		return str;

	}

	public void setVardiyaDate(Date value) {
		boolean gunDurum = Boolean.TRUE;
		this.setVardiyaDateStr(null);
		if (value != null) {
			gunDurum = PdksUtil.tarihKarsilastirNumeric(Calendar.getInstance().getTime(), value) != 1;
			this.setVardiyaDateStr(PdksUtil.convertToDateString(value, "yyyyMMdd"));
		}
		setBitmemisGun(gunDurum);
		this.vardiyaDate = value;
	}

	@Transient
	public String getTarihStr() {
		return this.getVardiyaDateStr();
	}

	@Transient
	public Vardiya getIslemVardiya() {
		if (vardiyaDate != null && vardiya != null) {
			if (islemVardiya == null) {
				setVardiyaZamani();
				if (islemVardiya == null) {
					Vardiya vardiyaKopya = (Vardiya) vardiya.clone();
					vardiyaKopya.setKopya(Boolean.TRUE);
					setIslemVardiya(vardiyaKopya);
					if (islemVardiya != null) {
						if (oncekiVardiyaGun != null && oncekiVardiyaGun.getIslemVardiya() != null)
							islemVardiya.setOncekiVardiya(oncekiVardiyaGun.getIslemVardiya());
						islemVardiya.setVardiyaTarih(vardiyaDate);
						islemVardiya.setVardiyaZamani(this);
					}
				}
			}
		}
		return islemVardiya;
	}

	public void setIslemVardiya(Vardiya islemVardiya) {
		this.islemVardiya = islemVardiya;
	}

	@Transient
	public ArrayList<HareketKGS> getOrjinalHareketler() {
		ArrayList<HareketKGS> orjinalHareketler = null;
		if (hareketler != null) {
			orjinalHareketler = new ArrayList<HareketKGS>();
			List<HareketKGS> hareketList = gecerliHareketler == null ? hareketler : gecerliHareketler;
			for (HareketKGS kgsHareket : hareketList) {
				try {
					if (kgsHareket.getId() != null)
						if (kgsHareket.getId().startsWith(HareketKGS.GIRIS_ISLEM_YAPAN_SIRKET_KGS) || kgsHareket.getId().startsWith(HareketKGS.GIRIS_ISLEM_YAPAN_SIRKET_PDKS))
							orjinalHareketler.add(kgsHareket);
				} catch (Exception e) {
				}

			}
		}
		return orjinalHareketler;
	}

	@Transient
	public ArrayList<HareketKGS> getHareketler() {
		return hareketler;
	}

	public void setHareketler(ArrayList<HareketKGS> hareketler) {
		this.hareketler = hareketler;
	}

	@Transient
	public ArrayList<HareketKGS> getGirisHareketleri() {
		return girisHareketleri;
	}

	public void setGirisHareketleri(ArrayList<HareketKGS> girisHareketleri) {
		this.girisHareketleri = girisHareketleri;
	}

	@Transient
	public ArrayList<HareketKGS> getCikisHareketleri() {
		return cikisHareketleri;
	}

	public void setCikisHareketleri(ArrayList<HareketKGS> cikisHareketleri) {
		this.cikisHareketleri = cikisHareketleri;
	}

	@Transient
	public boolean isHareketHatali() {
		return hareketHatali;
	}

	public void setHareketHatali(boolean value) {
		if (value) {
			if (this.getVardiyaDateStr().endsWith("1219"))
				logger.debug(getVardiyaKeyStr());
		}
		this.hareketHatali = value;
	}

	@Transient
	public ArrayList<PersonelIzin> getIzinler() {
		return izinler;
	}

	public void setIzinler(ArrayList<PersonelIzin> izinler) {
		this.izinler = izinler;
	}

	@Transient
	public List<PersonelFazlaMesai> getFazlaMesailer() {
		if (fazlaMesailer != null)
			logger.debug(this.getVardiyaKeyStr() + " " + fazlaMesailer.size());
		return fazlaMesailer;
	}

	public void setFazlaMesailer(List<PersonelFazlaMesai> value) {
		if (value != null)
			logger.debug(this.getVardiyaKeyStr() + " " + value.size());
		this.fazlaMesailer = value;
	}

	@Transient
	public double getSaatIzinSuresi(boolean ekle) {
		double saatSure = 0.0d;
		if (this.getIzinler() != null && this.getIzin() == null) {
			for (PersonelIzin izin : this.getIzinler()) {
				IzinTipi izinTipi = izin.getIzinTipi();
				if (izin.isGunlukIzin() == false) {
					if (ekle) {
						if (izinTipi.isEkleCGS())
							saatSure += izin.getIzinSuresi();
					} else if (izinTipi.isCikarCGS())
						saatSure += izin.getIzinSuresi();
				}
			}
		}
		return saatSure;
	}

	@Transient
	public double getCalismaSuresi() {
		if (calismaSuresi > 0) {
			calismaSuresi = PdksUtil.setSureDoubleTypeRounded(calismaSuresi, yarimYuvarla);
			if (this.getVardiyaDateStr().endsWith("0810"))
				logger.debug("getCalismaSuresi " + calismaSuresi);
		}

		return calismaSuresi;
	}

	@Transient
	public double getCalismaARGESuresi() {
		if (calismaSuresi > 0) {
			// calismaSuresi = PdksUtil.setSureDoubleTypeRounded(calismaSuresi, yarimYuvarla);
			if (this.getVardiyaDateStr().endsWith("0810"))
				logger.debug("getCalismaSuresi " + calismaSuresi);
		}

		return calismaSuresi;
	}

	public void setCalismaSuresi(double value) {

		if (this.getVardiyaDateStr().endsWith("1214"))
			if (value != 0.0d) {
				logger.debug("setCalismaSuresi " + value);
			}
		this.calismaSuresi = value;
	}

	@Transient
	public void addCalismaSuresi(double value) {
		if (this.getVardiyaDateStr().endsWith("1214")) {
			if (value != 0.0d)
				logger.debug("addCalismaSuresi " + value);
		}

		calismaSuresi += value;
	}

	@Transient
	public double getHaftaTatilDigerSure() {
		return haftaTatilDigerSure;
	}

	public void setHaftaTatilDigerSure(double value) {
		this.haftaTatilDigerSure = value;
	}

	public void addHaftaTatilDigerSure(double value) {
		if (value != 0.0d)
			logger.debug(value);
		this.haftaTatilDigerSure += value;
	}

	@Transient
	public double getToplamSure() {
		double toplamSure = getResmiTatilSure() + getCalismaSuresi();
		return toplamSure;
	}

	@Transient
	public double getCalismaNetSuresi() {
		double netSure = calismaSuresi - (resmiTatilSure + haftaCalismaSuresi);
		return netSure;
	}

	@Transient
	public double getHaftaCalismaSuresi() {
		return haftaCalismaSuresi;
	}

	public void setHaftaCalismaSuresi(double value) {
		this.haftaCalismaSuresi = value;
	}

	@Transient
	public void addHaftaCalismaSuresi(double value) {
		if (value > 0.0d && isFiiliHesapla())
			logger.debug(value);
		haftaCalismaSuresi += value;
	}

	@Transient
	public void addPersonelFazlaMesai(PersonelFazlaMesai personelFazlaMesai) {
		if (fazlaMesailer == null)
			fazlaMesailer = new ArrayList<PersonelFazlaMesai>();
		fazlaMesailer.add(personelFazlaMesai);
	}

	@Transient
	public void addFazlaMesaiTalep(FazlaMesaiTalep ft) {
		if (fazlaMesaiTalepler == null)
			fazlaMesaiTalepler = new ArrayList<FazlaMesaiTalep>();
		fazlaMesaiTalepler.add(ft);
	}

	@Transient
	public void addPersonelIzin(PersonelIzin personelIzin) {
		IzinTipi izinTipi = personelIzin.isSaatlikIzin() ? personelIzin.getIzinTipi() : null;
		if (izinTipi != null && izinTipi.getSaatGosterilecek() != null && izinTipi.getSaatGosterilecek()) {
			if (izinler == null)
				izinler = new ArrayList<PersonelIzin>();
			if (personelIzin.isGunlukOldu()) {
				this.setIzin(personelIzin);
				personelIzin.setGunlukOldu(Boolean.TRUE);
			}
			boolean ekle = personelIzin.isGunlukOldu() == false;
			for (PersonelIzin izin : izinler) {
				if (personelIzin.getId() != null && izin.getId().equals(personelIzin.getId()))
					ekle = false;
			}
			if (ekle)
				izinler.add(personelIzin);
		}
	}

	@Transient
	public boolean addHareket(HareketKGS hareket, boolean hareketDuzelt) {
		boolean durum = Boolean.FALSE, devam = Boolean.TRUE;
		Date zaman1 = PdksUtil.tariheGunEkleCikar(this.getVardiyaDate(), -2);
		boolean argeDurum = calismaModeli != null && (calismaModeli.isArgemi() || calismaModeli.getArgeMesaiGoster());
		try {
			Date tarihHareket = PdksUtil.getDate(PdksUtil.tariheGunEkleCikar(hareket.getZaman(), -1)), sonCalismaTarihi = PdksUtil.getDate(hareket.getPersonel().getPdksPersonel().getSskCikisTarihi());
			devam = PdksUtil.tarihKarsilastirNumeric(sonCalismaTarihi, tarihHareket) != -1;

			if (calismaModeli != null && hareket.getKapiKGS() != null && hareket.getKapiKGS().getKapi().isArgeMi()) {
				if (argeDurum == false)
					devam = false;
			}
			// !tarihHareket.after(hareket.getPersonel().getPdksPersonel().getSonCalismaTarihi());
		} catch (Exception e) {
			devam = Boolean.TRUE;
		}

		if (!devam) {
			logger.debug("");
		}
		if (devam && hareket.getOrjinalZaman().after(zaman1)) {
			if (this.getIslemVardiya() == null)
				setVardiyaZamani();
			Kapi kapi = null;
			try {
				kapi = hareket.getKapiView().getKapi();
			} catch (Exception e) {
				logger.error("PDKS hata in : \n");
				e.printStackTrace();
				logger.error("PDKS hata out : " + e.getMessage());
				kapi = null;
			}
			if (kapi != null) {

				if (kapi.isYemekHaneKapi()) {
					if (yemekHareketleri == null)
						yemekHareketleri = new ArrayList<HareketKGS>();
					yemekHareketleri.add(hareket);
				} else if (this.getIslemVardiya() != null) {
					try {
						if (this.getIslemVardiya().getVardiyaFazlaMesaiBasZaman() == null)
							this.getIslemVardiya().setVardiyaFazlaMesaiBasZaman(this.getIslemVardiya().getVardiyaTelorans1BasZaman());
						if (this.getIslemVardiya().getVardiyaFazlaMesaiBitZaman() == null)
							this.getIslemVardiya().setVardiyaFazlaMesaiBitZaman(this.getIslemVardiya().getVardiyaTelorans2BitZaman());
						if (hareket.getZaman().getTime() >= this.getIslemVardiya().getVardiyaFazlaMesaiBasZaman().getTime() && hareket.getZaman().getTime() <= this.getIslemVardiya().getVardiyaFazlaMesaiBitZaman().getTime()) {
							durum = true;
							if (this.isIzinli() && hareket.getDenklestirmeAyDurum()) {
								PersonelHareketIslem islem = hareket.getIslem();
								Tanim neden = islem != null ? islem.getNeden() : null;
								if (neden != null)
									durum = neden.getKodu() == null || neden.getKodu().equals(PersonelDinamikAlan.ALAN_KART_OKUTMUYOR) == false;
							}
							if (durum)
								durum = hareketKontrolZamansiz(hareket, hareketDuzelt);
							else
								hareket.setDurum(HareketKGS.DURUM_BLOKE);

						}
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}

			}
		}

		return durum;

	}

	/**
	 * @param hareket
	 * @param hareketDuzelt
	 * @return
	 */
	@Transient
	public boolean hareketKontrolZamansiz(HareketKGS hareket, Boolean hareketDuzelt) {
		Kapi kapi = null;

		try {
			kapi = hareket.getKapiView().getKapi();
		} catch (Exception e) {
			logger.error("PDKS hata in : \n");
			e.printStackTrace();
			logger.error("PDKS hata out : " + e.getMessage());
			kapi = null;
		}
		boolean durum = Boolean.TRUE, argeAyir = kapi != null && kapi.isArgeMi() && kapi.isArgePuantajEklenir() == false;

		if (hareketDuzelt && vardiyaDateStr.endsWith("0514"))
			logger.debug(hareket.getId());
		if (kapi != null && hareket != null && (kapi.isGirisKapi() || kapi.isCikisKapi())) {
			HareketKGS yeniHareket = (HareketKGS) hareket.clone();
			yeniHareket.setOrjinalZaman((Date) hareket.getZaman().clone());
			boolean ekle = Boolean.TRUE;
			if (argeAyir == false) {
				if (hareketler == null) {
					hareketler = new ArrayList<HareketKGS>();
					// setHareketHatali(kapi.isCikisKapi());
				}
			} else {
				if (argeHareketler == null) {
					argeHareketler = new ArrayList<HareketKGS>();
					// setHareketHatali(kapi.isCikisKapi());
				}
			}
			KapiSirket kapiSirket = hareket.getKapiView().getKapiKGS() != null ? hareket.getKapiView().getKapiKGS().getKapiSirket() : null;
			if (argeAyir == false) {
				if (!hareketler.isEmpty()) {
					int indexSon = hareketler.size() - 1;
					HareketKGS oncekiHareket = hareketler.get(indexSon);
					Double fark = PdksUtil.getDakikaFarki(hareket.getZaman(), oncekiHareket.getZaman());
					if (kapi.isGirisKapi()) {
						if (oncekiHareket.getKapiView().getKapi().isGirisKapi()) {
							if (fark < beklemeSuresi) {
								boolean duzelt = false;
								KapiSirket oncekiKapiSirket = oncekiHareket.getKapiView().getKapiKGS() != null ? oncekiHareket.getKapiView().getKapiKGS().getKapiSirket() : null;
								if (oncekiKapiSirket != null && kapiSirket != null) {
									duzelt = oncekiKapiSirket.getId().equals(kapiSirket.getId()) || hareket.getZaman().getTime() <= kapiSirket.getBitTarih().getTime();
								} else
									duzelt = true;

								if (duzelt) {
									// String pattern = PdksUtil.getDateTimeLongFormat();
									// logger.info(hareket.getId() + " " + PdksUtil.convertToDateString(hareket.getOrjinalZaman(), pattern) + "\n" + oncekiHareket.getId() + " " + PdksUtil.convertToDateString(oncekiHareket.getOrjinalZaman(), pattern));
									hareket.setMukerrerHareket(oncekiHareket);
									oncekiHareket.setMukerrerHareket(hareket);
									if (oncekiHareket.getId().startsWith(HareketKGS.AYRIK_HAREKET) == false)
										addGecersizHareketler(hareket);
								}
								ekle = Boolean.FALSE;
							}
						}

					} else if (oncekiHareket.getKapiView().getKapi().isCikisKapi()) {
						if (fark < beklemeSuresi) {
							ekle = Boolean.FALSE;
							KapiSirket oncekiKapiSirket = oncekiHareket.getKapiView().getKapiKGS() != null ? oncekiHareket.getKapiView().getKapiKGS().getKapiSirket() : null;

							boolean duzelt = false;
							if (oncekiKapiSirket != null && kapiSirket != null) {
								duzelt = oncekiKapiSirket.getId().equals(kapiSirket.getId()) || yeniHareket.getZaman().getTime() <= kapiSirket.getBitTarih().getTime();
							} else
								duzelt = true;
							if (duzelt) {
								if (hareketDuzelt) {
									if (yeniHareket.getZaman().getTime() <= islemVardiya.getVardiyaTelorans2BasZaman().getTime())
										yeniHareket.setZaman(islemVardiya.getVardiyaBasZaman());
									else if (yeniHareket.getZaman().getTime() >= islemVardiya.getVardiyaTelorans1BitZaman().getTime())
										yeniHareket.setZaman(islemVardiya.getVardiyaBitZaman());

								}
								indexSon = cikisHareketleri.size() - 1;
								cikisHareketleri.set(indexSon, yeniHareket);
								indexSon = hareketler.size() - 1;
								oncekiHareket.setMukerrerHareket(hareket);
								hareket.setMukerrerHareket(oncekiHareket);
								if (oncekiHareket.getId().startsWith(HareketKGS.AYRIK_HAREKET) == false)
									addGecersizHareketler(oncekiHareket);
								hareketler.set(indexSon, yeniHareket);
							}

						} else {
							// hareket.setDurum(HareketKGS.DURUM_BLOKE);

						}

					}

				}
			} else {
				if (!argeHareketler.isEmpty()) {
					int indexSon = argeHareketler.size() - 1;
					HareketKGS oncekiHareket = argeHareketler.get(indexSon);
					Double fark = PdksUtil.getDakikaFarki(hareket.getZaman(), oncekiHareket.getZaman());
					if (kapi.isGirisKapi()) {
						if (oncekiHareket.getKapiView().getKapi().isGirisKapi()) {
							if (fark < beklemeSuresi) {
								boolean duzelt = false;
								KapiSirket oncekiKapiSirket = oncekiHareket.getKapiView().getKapiKGS() != null ? oncekiHareket.getKapiView().getKapiKGS().getKapiSirket() : null;
								if (oncekiKapiSirket != null && kapiSirket != null) {
									duzelt = oncekiKapiSirket.getId().equals(kapiSirket.getId()) || hareket.getZaman().getTime() <= kapiSirket.getBitTarih().getTime();
								} else
									duzelt = true;

								if (duzelt) {
									// String pattern = PdksUtil.getDateTimeLongFormat();
									// logger.info(hareket.getId() + " " + PdksUtil.convertToDateString(hareket.getOrjinalZaman(), pattern) + "\n" + oncekiHareket.getId() + " " + PdksUtil.convertToDateString(oncekiHareket.getOrjinalZaman(), pattern));
									hareket.setMukerrerHareket(oncekiHareket);
									oncekiHareket.setMukerrerHareket(hareket);
									if (oncekiHareket.getId().startsWith(HareketKGS.AYRIK_HAREKET) == false)
										addGecersizHareketler(hareket);
								}
								ekle = Boolean.FALSE;
							}
						}

					} else if (oncekiHareket.getKapiView().getKapi().isCikisKapi()) {
						if (fark < beklemeSuresi) {
							ekle = Boolean.FALSE;
							KapiSirket oncekiKapiSirket = oncekiHareket.getKapiView().getKapiKGS() != null ? oncekiHareket.getKapiView().getKapiKGS().getKapiSirket() : null;

							boolean duzelt = false;
							if (oncekiKapiSirket != null && kapiSirket != null) {
								duzelt = oncekiKapiSirket.getId().equals(kapiSirket.getId()) || yeniHareket.getZaman().getTime() <= kapiSirket.getBitTarih().getTime();
							} else
								duzelt = true;
							if (duzelt) {
								if (hareketDuzelt) {
									if (yeniHareket.getZaman().getTime() <= islemVardiya.getVardiyaTelorans2BasZaman().getTime())
										yeniHareket.setZaman(islemVardiya.getVardiyaBasZaman());
									else if (yeniHareket.getZaman().getTime() >= islemVardiya.getVardiyaTelorans1BitZaman().getTime())
										yeniHareket.setZaman(islemVardiya.getVardiyaBitZaman());

								}
								indexSon = argeCikisHareketleri.size() - 1;
								argeCikisHareketleri.set(indexSon, yeniHareket);
								indexSon = argeHareketler.size() - 1;
								oncekiHareket.setMukerrerHareket(hareket);
								hareket.setMukerrerHareket(oncekiHareket);
								if (oncekiHareket.getId().startsWith(HareketKGS.AYRIK_HAREKET) == false)
									addGecersizHareketler(oncekiHareket);
								argeHareketler.set(indexSon, yeniHareket);
							}

						} else {
							// hareket.setDurum(HareketKGS.DURUM_BLOKE);

						}
					}

				}
			}

			if (ekle) {
				if (argeAyir == false) {
					if (!hareketHatali && !hareketler.isEmpty()) {
						HareketKGS sonHareket = hareketler.get(hareketler.size() - 1);
						boolean hh = sonHareket.getKapiView().getKapi().getTipi().getKodu().equals(kapi.getTipi().getKodu());
						if (hh) {
							logger.debug(getVardiyaKeyStr() + " " + hareket.getId() + " " + hareket.getZaman());
						}
						setHareketHatali(hh);
					}
					hareketler.add(hareket);
					if (hareketDuzelt) {

						if (yeniHareket.getZaman().getTime() <= islemVardiya.getVardiyaTelorans2BasZaman().getTime())
							yeniHareket.setZaman(islemVardiya.getVardiyaBasZaman());
						else if (yeniHareket.getZaman().getTime() >= islemVardiya.getVardiyaTelorans1BitZaman().getTime())
							yeniHareket.setZaman(islemVardiya.getVardiyaBitZaman());

						if (izinler != null) {
							for (Iterator iterator = izinler.iterator(); iterator.hasNext();) {
								PersonelIzin izin = (PersonelIzin) iterator.next();
								if (izin.getBaslangicZamani().getTime() <= yeniHareket.getZaman().getTime() && izin.getBitisZamani().getTime() >= yeniHareket.getZaman().getTime()) {
									if (yeniHareket.getKapiView().getKapi().isGirisKapi())
										yeniHareket.setZaman(izin.getBitisZamani());
									else if (yeniHareket.getKapiView().getKapi().isCikisKapi())
										yeniHareket.setZaman(izin.getBaslangicZamani());
								}

							}
						}

					}
					if (yeniHareket.getKapiView().getKapi().isGirisKapi()) {
						if (girisHareketleri == null)
							girisHareketleri = new ArrayList<HareketKGS>();
						if (girisHareketleri.isEmpty())
							ilkGiris = yeniHareket;
						girisHareketleri.add(yeniHareket);

					} else if (yeniHareket.getKapiView().getKapi().isCikisKapi()) {
						if (cikisHareketleri == null)
							cikisHareketleri = new ArrayList<HareketKGS>();
						cikisHareketleri.add(yeniHareket);
						sonCikis = yeniHareket;
					}

				} else {
					if (!hareketHatali && !argeHareketler.isEmpty()) {
						HareketKGS sonHareket = argeHareketler.get(argeHareketler.size() - 1);
						boolean hh = sonHareket.getKapiView().getKapi().getTipi().getKodu().equals(kapi.getTipi().getKodu());
						if (hh) {
							logger.debug(getVardiyaKeyStr() + " " + hareket.getId() + " " + hareket.getZaman());
						}
						// setHareketHatali(hh);
					}
					argeHareketler.add(hareket);
					if (hareketDuzelt) {

						if (yeniHareket.getZaman().getTime() <= islemVardiya.getVardiyaTelorans2BasZaman().getTime())
							yeniHareket.setZaman(islemVardiya.getVardiyaBasZaman());
						else if (yeniHareket.getZaman().getTime() >= islemVardiya.getVardiyaTelorans1BitZaman().getTime())
							yeniHareket.setZaman(islemVardiya.getVardiyaBitZaman());

						if (izinler != null) {
							for (Iterator iterator = izinler.iterator(); iterator.hasNext();) {
								PersonelIzin izin = (PersonelIzin) iterator.next();
								if (izin.getBaslangicZamani().getTime() <= yeniHareket.getZaman().getTime() && izin.getBitisZamani().getTime() >= yeniHareket.getZaman().getTime()) {
									if (yeniHareket.getKapiView().getKapi().isGirisKapi())
										yeniHareket.setZaman(izin.getBitisZamani());
									else if (yeniHareket.getKapiView().getKapi().isCikisKapi())
										yeniHareket.setZaman(izin.getBaslangicZamani());
								}

							}
						}

					}
					if (yeniHareket.getKapiView().getKapi().isGirisKapi()) {
						if (argeGirisHareketleri == null)
							argeGirisHareketleri = new ArrayList<HareketKGS>();
						if (argeGirisHareketleri.isEmpty())
							ilkGiris = yeniHareket;
						argeGirisHareketleri.add(yeniHareket);

					} else if (yeniHareket.getKapiView().getKapi().isCikisKapi()) {
						if (argeCikisHareketleri == null)
							argeCikisHareketleri = new ArrayList<HareketKGS>();
						argeCikisHareketleri.add(yeniHareket);
						sonCikis = yeniHareket;
					}

				}
			}

		}

		return durum;
	}

	@Transient
	public void addPersonelHareket(HareketKGS hareket) {
		if (hareket != null && (hareket.getKapiView().getKapi().isGirisKapi() || hareket.getKapiView().getKapi().isCikisKapi())) {
			if (hareketler == null) {
				hareketler = new ArrayList<HareketKGS>();
				setHareketHatali(hareket.getKapiView().getKapi().isCikisKapi());
			}
			if (!hareketHatali && !hareketler.isEmpty()) {
				HareketKGS sonHareket = hareketler.get(hareketler.size() - 1);
				setHareketHatali(sonHareket.getKapiView().getKapi().getTipi().getKodu().equals(hareket.getKapiView().getKapi().getTipi().getKodu()));
			}
			hareketler.add(hareket);
			HareketKGS yeniHareket = (HareketKGS) hareket.clone();
			long yeniHareketZaman = yeniHareket.getZaman().getTime();
			if ((yeniHareketZaman <= islemVardiya.getVardiyaTelorans2BasZaman().getTime()) && (yeniHareketZaman >= islemVardiya.getVardiyaTelorans1BasZaman().getTime()))
				yeniHareket.setZaman(islemVardiya.getVardiyaBasZaman());
			else if ((yeniHareketZaman >= islemVardiya.getVardiyaTelorans1BitZaman().getTime()) && (yeniHareketZaman <= islemVardiya.getVardiyaTelorans2BitZaman().getTime()))
				yeniHareket.setZaman(islemVardiya.getVardiyaBitZaman());

			if (yeniHareket.getKapiView().getKapi().isGirisKapi()) {
				if (girisHareketleri == null)
					girisHareketleri = new ArrayList<HareketKGS>();
				girisHareketleri.add(yeniHareket);
			} else if (yeniHareket.getKapiView().getKapi().isCikisKapi()) {
				if (cikisHareketleri == null)
					cikisHareketleri = new ArrayList<HareketKGS>();
				cikisHareketleri.add(yeniHareket);
			}

		}

	}

	@Transient
	public HareketKGS getGirisHareket() {
		HareketKGS hareket = ilkGiris;
		if (hareket == null)
			hareket = girisHareketleri != null ? girisHareketleri.get(0) : null;
		return hareket;
	}

	@Transient
	public HareketKGS getCikisHareket() {
		HareketKGS hareket = sonCikis;
		if (hareket == null)
			hareket = cikisHareketleri != null ? cikisHareketleri.get(cikisHareketleri.size() - 1) : null;
		return hareket;
	}

	@Transient
	public HareketKGS getSonGirisHareket() {
		HareketKGS hareket = girisHareketleri != null ? girisHareketleri.get(girisHareketleri.size() - 1) : null;
		return hareket;
	}

	@Transient
	public Date getVardiyaFazlaMesaiBasZaman() {
		if (islemVardiya == null)
			setVardiyaZamani();
		return islemVardiya != null ? islemVardiya.getVardiyaFazlaMesaiBasZaman() : null;
	}

	@Transient
	public Boolean getHareketDurum() {
		if (vardiyaDateStr.endsWith("1219"))
			logger.debug("");
		boolean hareketDurum = (hareketler == null || !hareketHatali);
		if (hareketDurum && hareketler != null)
			hareketDurum = girisHareketleri != null && cikisHareketleri != null && girisHareketleri.size() == cikisHareketleri.size();
		if (islemVardiya != null) {
			try {
				if (!hareketDurum)
					hareketDurum = ayrikHareketVar == false && islemVardiya.getVardiyaBitZaman().getTime() > new Date().getTime();

			} catch (Exception e) {
				e.printStackTrace();
			}

		}
		boolean sonDurum = hareketDurum && onayli;

		return sonDurum;
	}

	@Transient
	public String getTdClass() {
		return tdClass;
	}

	public void setTdClass(String tdClass) {
		this.tdClass = tdClass;
	}

	@Transient
	public double getNormalSure() {
		return normalSure;
	}

	public void setNormalSure(double normalSure) {
		this.normalSure = normalSure;
	}

	@Transient
	public Tatil getTatil() {
		return tatil;
	}

	public void setTatil(Tatil value) {
		this.tatil = value;
		if (value != null && vardiya != null && value.getVardiyaMap() != null) {
			if (value.getVardiyaMap().containsKey(vardiya.getId())) {
				Tatil tatilNew = (Tatil) value.clone();
				Vardiya vardiyaTatil = value.getVardiyaMap().get(vardiya.getId());
				if (islemVardiya != null)
					islemVardiya.setArifeCalismaSure(vardiyaTatil.getArifeCalismaSure());
				vardiya.setArifeCalismaSure(vardiyaTatil.getArifeCalismaSure());
				tatilNew.setBasTarih(vardiyaTatil.getArifeBaslangicTarihi());
				if (tatilNew.getOrjTatil() != null && vardiyaTatil.getArifeBaslangicTarihi() != null) {
					Tatil orjTatil = (Tatil) tatilNew.getOrjTatil().clone();
					orjTatil.setBasTarih(vardiyaTatil.getArifeBaslangicTarihi());
					tatilNew.setOrjTatil(orjTatil);
				}
				this.tatil = tatilNew;
			}

		}

	}

	@Transient
	public boolean isIzinli() {
		boolean izinli = izin != null;
		if (!izinli)
			izinli = vardiya != null && vardiya.isIzinVardiya();
		return izinli;
	}

	@Transient
	public PersonelIzin getIzin() {

		return izin;
	}

	public void setIzin(PersonelIzin value) {
		if (vardiyaDateStr.endsWith("0514")) {
			if (value != null)
				logger.debug(vardiyaDateStr + " " + value.getId() + " " + value.getAciklama());
			else
				logger.debug("");
		}
		this.izin = value;
	}

	@Transient
	public VardiyaSablonu getVardiyaSablonu() {
		return vardiyaSablonu;
	}

	public void setVardiyaSablonu(VardiyaSablonu vardiyaSablonu) {
		this.vardiyaSablonu = vardiyaSablonu;
	}

	public Vardiya setVardiyaZamani() {
		if (vardiya != null && vardiyaDate != null) {
			if (!islendi || islemVardiya == null) {
				setIslendi(Boolean.TRUE);
				if ((sonrakiVardiya == null && oncekiVardiyaGun == null) || islemVardiya == null) {
					Vardiya vardiyaKopya = (Vardiya) vardiya.clone();
					vardiyaKopya.setKopya(Boolean.TRUE);
					setIslemVardiya(vardiyaKopya);
				}
				if (islemVardiya != null) {
					if (oncekiVardiyaGun != null && oncekiVardiyaGun.getIslemVardiya() != null)
						islemVardiya.setOncekiVardiya(oncekiVardiyaGun.getIslemVardiya());
					islemVardiya.setSonrakiVardiya(sonrakiVardiya);
					islemVardiya.setVardiyaTarih(vardiyaDate);
					islemVardiya.setVardiyaZamani(this);
				}
			}
		}
		return islemVardiya;

	}

	public Vardiya setIslemVardiyaZamani() {
		if (vardiya != null && vardiyaDate != null && !islendi && islemVardiya == null) {
			setIslendi(Boolean.TRUE);
			Vardiya vardiyaKopya = (Vardiya) vardiya.clone();
			vardiyaKopya.setKopya(Boolean.TRUE);
			setIslemVardiya(vardiyaKopya);
			islemVardiya.setVardiyaTarih(vardiyaDate);
			islemVardiya.setVardiyaZamani(this);
		}
		return islemVardiya;

	}

	@Transient
	public String getBasSaatDakikaStr() {
		StringBuilder aciklama = new StringBuilder(PdksUtil.textBaslangicinaKarakterEkle(String.valueOf(basSaat), '0', 2));
		if (basDakika > 0)
			aciklama.append(":" + PdksUtil.textBaslangicinaKarakterEkle(String.valueOf(basDakika), '0', 2));
		String str = aciklama.toString();
		aciklama = null;
		return str;
	}

	@Transient
	public String getBitSaatDakikaStr() {
		StringBuilder aciklama = new StringBuilder(PdksUtil.textBaslangicinaKarakterEkle(String.valueOf(bitSaat), '0', 2));
		if (bitDakika > 0)
			aciklama.append(":" + PdksUtil.textBaslangicinaKarakterEkle(String.valueOf(bitDakika), '0', 2));
		String str = aciklama.toString();
		aciklama = null;
		return str;
	}

	@Transient
	public String getVardiyaAciklama() {
		String vardiyaAdi = vardiya != null ? vardiya.getVardiyaTipiAciklama() : "";
		if (vardiya != null && vardiya.isCalisma()) {
			setVardiyaZamani();
			if (getIslemVardiya() != null)
				vardiyaAdi = PdksUtil.convertToDateString(islemVardiya.getBasZaman(), PdksUtil.getSaatFormat()) + " - " + PdksUtil.convertToDateString(islemVardiya.getBitZaman(), PdksUtil.getSaatFormat());
		}
		return vardiyaAdi;
	}

	@Transient
	public String getVardiyaZamanAciklama() {
		StringBuilder vardiyaAdi = new StringBuilder();
		try {
			if (vardiya != null && vardiya.isCalisma()) {
				if (ilkGiris == null && sonCikis == null && islemVardiya == null)
					setVardiyaZamani();
				if (!islemVardiya.isFarkliGun()) {
					vardiyaAdi.append(PdksUtil.convertToDateString(islemVardiya.getVardiyaBasZaman(), PdksUtil.getDateFormat()) + " " + islemVardiya.getBasSaatDakikaStr() + "-");
					vardiyaAdi.append(islemVardiya.getBitSaatDakikaStr());
				} else {
					vardiyaAdi.append(PdksUtil.convertToDateString(islemVardiya.getVardiyaBasZaman(), PdksUtil.getDateFormat() + " H:mm") + "-");
					vardiyaAdi.append(PdksUtil.convertToDateString(islemVardiya.getVardiyaBitZaman(), PdksUtil.getDateFormat() + " H:mm"));
				}

			}
		} catch (Exception e) {
			logger.error("PDKS hata in : \n");
			e.printStackTrace();
			logger.error("PDKS hata out : " + e.getMessage());
			vardiyaAdi = null;
			vardiyaAdi = new StringBuilder();
		}

		String str = vardiyaAdi.toString();
		vardiyaAdi = null;
		return str;
	}

	@Transient
	public String getVardiyaZamanAdi() {
		StringBuilder vardiyaAdi = new StringBuilder(PdksUtil.convertToDateString(vardiyaDate, PdksUtil.getDateFormat()));
		String vardiyaZaman = getVardiyaAciklama();
		vardiyaAdi.append(" " + vardiyaZaman);
		String str = vardiyaAdi.toString();
		vardiyaAdi = null;
		return str;
	}

	@Transient
	public String getVardiyaAdi() {
		String vardiyaAdi = null;
		try {
			vardiyaAdi = getVardiyaAciklama();
			if (izin != null && izin.isPlandaGoster())
				vardiyaAdi = izin.getIzinTipi().getIzinTipiTanim().getAciklama();
		} catch (Exception e) {
			e.printStackTrace();
		}

		return vardiyaAdi;
	}

	@Transient
	public ArrayList<Vardiya> getVardiyalar() {
		return vardiyalar;
	}

	public void setVardiyalar(ArrayList<Vardiya> value) {
		if (value != null)
			logger.debug(id);
		this.vardiyalar = value;
	}

	/**
	 * @param value
	 */
	public void setKontrolVardiyalar(ArrayList<Vardiya> value, boolean durum) {
		this.vardiyalar = value;
		if (value != null && vardiya != null && (durum || vardiya.isFMI() || vardiya.getDurum().equals(Boolean.FALSE)) && vardiya.getId() != null) {
			boolean ekle = true;
			Long vId = vardiya.getId();
			for (Vardiya vardiya1 : vardiyalar) {
				if (vardiya1.getId().equals(vId))
					ekle = false;
			}
			if (ekle) {
				ArrayList<Vardiya> yeniVardiyalar = new ArrayList<Vardiya>();
				yeniVardiyalar.addAll(value);
				yeniVardiyalar.add(vardiya);
				this.vardiyalar = yeniVardiyalar;
			}
		}

	}

	@Transient
	public List<Vardiya> getVardiyaList() {
		List<Vardiya> vardiyaList = null;
		if (tatil != null)
			vardiyaList = vardiyalar;
		else {
			vardiyaList = new ArrayList<Vardiya>();
			for (Iterator<Vardiya> iterator = vardiyaList.iterator(); iterator.hasNext();) {
				Vardiya vardiya = iterator.next();

				vardiyaList.add(vardiya);
			}
		}
		return vardiyaList;
	}

	@Transient
	public String getGunClass() {
		String classAdi = "";
		try {
			if (tatil != null)
				classAdi = !tatil.isYarimGunMu() ? "bayram" : "arife";
		} catch (Exception e) {
			logger.error("PDKS hata in : \n");
			e.printStackTrace();
			logger.error("PDKS hata out : " + e.getMessage());
			classAdi = "";
		}
		return classAdi;
	}

	@Transient
	public String getGunAdi() {
		String gunAdi = "";
		try {
			if (tatil != null)
				gunAdi = tatil.getAciklama();
		} catch (Exception e) {
			logger.error("PDKS hata in : \n");
			e.printStackTrace();
			logger.error("PDKS hata out : " + e.getMessage());
			gunAdi = "";
		}
		return gunAdi;
	}

	@Transient
	public String getVardiyaKeyStr() {

		String key = (personel != null ? personel.getSicilNo() : "") + "_" + getVardiyaDateStr();
		return key;

	}

	@Transient
	public String getVardiyaKey() {
		// if (!fiiliHesapla)
		// setIzin(null);
		String key = getVardiyaKeyStr();
		return key;

	}

	@Transient
	public String getVardiyaGunAciklama() {
		String aciklama = vardiyaDate != null ? PdksUtil.convertToDateString(vardiyaDate, "d MMMMM EEEEE") : "";
		return aciklama;

	}

	@Transient
	public String getVardiyaStyle() {
		String style = "calismaVar";
		if (vardiya != null) {
			if ((izin != null && izin.isPlandaGoster()) || vardiya.isRadyasyonIzni() || vardiya.isFMI())
				style = "izin";
			else if (!vardiya.isCalisma()) {
				if (vardiya.isHaftaTatil())
					style = "haftaTatil";
				else if (vardiya.isOff())
					style = "off";

			}

		}
		return style;

	}

	@Transient
	public boolean isPazar() {
		boolean pazar = false;
		if (vardiyaDate != null) {
			int gun = getHaftaninGunu();
			pazar = gun == Calendar.SUNDAY;
		}
		return pazar;
	}

	@Transient
	public boolean isHaftaTatil() {
		boolean tatilGunu = false;
		if (vardiyaDate != null && vardiya != null) {
			tatilGunu = vardiya.isHaftaTatil();
			if (!tatilGunu)
				tatilGunu = tatil != null && !tatil.isYarimGunMu();

		}

		return tatilGunu;
	}

	@Transient
	public boolean isTatilGunu() {
		boolean tatilGunu = false;
		if (vardiyaDate != null) {
			tatilGunu = !isHaftaIci();
			if (!tatilGunu)
				tatilGunu = tatil != null && !tatil.isYarimGunMu();

		}

		return tatilGunu;
	}

	@Transient
	public boolean isHaftaIci() {
		boolean haftaIci = false;
		if (vardiyaDate != null) {
			int gun = getHaftaninGunu();
			haftaIci = gun != Calendar.SATURDAY && gun != Calendar.SUNDAY;

		}

		return haftaIci;
	}

	@Transient
	public int getHaftaninGunu() {
		Calendar cal = Calendar.getInstance();
		cal.setTime(PdksUtil.getDate(vardiyaDate));
		int gun = cal.get(Calendar.DAY_OF_WEEK);
		return gun;
	}

	@Transient
	public ArrayList<HareketKGS> getYemekHareketleri() {
		return yemekHareketleri;
	}

	public void setYemekHareketleri(ArrayList<HareketKGS> yemekHareketleri) {
		this.yemekHareketleri = yemekHareketleri;
	}

	@Transient
	public boolean isBitmemisGun() {
		return bitmemisGun;
	}

	public void setBitmemisGun(boolean bitmemisGun) {
		this.bitmemisGun = bitmemisGun;
	}

	@Transient
	public HareketKGS getIlkGiris() {
		return ilkGiris;
	}

	public void setIlkGiris(HareketKGS ilkGiris) {
		this.ilkGiris = ilkGiris;
	}

	@Transient
	public HareketKGS getSonCikis() {
		return sonCikis;
	}

	public void setSonCikis(HareketKGS sonCikis) {
		this.sonCikis = sonCikis;
	}

	@Transient
	public Vardiya getSonrakiVardiya() {
		return sonrakiVardiya;
	}

	public void setSonrakiVardiya(Vardiya sonrakVardiya) {
		this.sonrakiVardiya = sonrakVardiya;
	}

	@Transient
	public Vardiya getYeniVardiya() {
		return yeniVardiya;
	}

	public void setYeniVardiya(Vardiya yeniVardiya) {
		this.yeniVardiya = yeniVardiya;
	}

	@Transient
	public double getResmiTatilSure() {
		return resmiTatilSure;
	}

	@Transient
	public double getResmiTatilToplamSure() {
		double resmiTatilToplamSure = resmiTatilSure + (resmiTatilKanunenEklenenSure != null ? resmiTatilKanunenEklenenSure.doubleValue() : 0.0d);

		if (resmiTatilToplamSure > 0.0d)
			logger.debug(resmiTatilToplamSure);
		return resmiTatilToplamSure;
	}

	@Transient
	public double getUcretiOdenenFazlaMesaiSaat() {
		return ucretiOdenenFazlaMesaiSaat;
	}

	public void setUcretiOdenenFazlaMesaiSaat(double value) {
		if (value != 0.0d) {
			logger.debug(this.getVardiyaDateStr() + " " + value);
		}
		this.ucretiOdenenFazlaMesaiSaat = value;
	}

	public void setResmiTatilSure(double value) {
		if (value != 0.0d) {
			if (this.getVardiyaDateStr().endsWith("0501"))
				logger.debug(value);
		}
		this.resmiTatilSure = value;
	}

	public void addResmiTatilSure(double value) {
		if (value != 0.0d) {
			if (this.getVardiyaDateStr().endsWith("0501"))
				logger.debug(value);
		}
		this.resmiTatilSure += value;
	}

	@Transient
	public boolean isAylikGirisYap() {
		boolean aylikGirisYap = ayinGunu || donemAcik;
		return aylikGirisYap;
	}

	@Transient
	public boolean isAyinGunu() {
		return ayinGunu;
	}

	@Transient
	public boolean isTatilMesai() {
		double tatilSure = getResmiTatilToplamSure() + haftaCalismaSuresi;
		return tatilSure > 0.0d;
	}

	@Transient
	public String getStyleClass() {
		String styleClass = "";
		if (tatil != null) {
			styleClass = tatil.isYarimGunMu() ? "Arife" : "Bayram";
		}
		return styleClass;
	}

	public void setAyinGunu(boolean value) {
		if (this.getVardiyaDateStr().endsWith("0731"))
			logger.debug(value);
		this.ayinGunu = value;
	}

	@Transient
	public String getTdClassYaz() {
		String classAdi = tdClass;
		if (vardiya != null && PdksUtil.hasStringValue(vardiya.getStyleClass()))
			classAdi = vardiya.getStyleClass();
		return classAdi;
	}

	@Transient
	public double getFazlaMesaiSure() {
		return fazlaMesaiSure;
	}

	public void setFazlaMesaiSure(double fazlaMesaiSure) {
		this.fazlaMesaiSure = fazlaMesaiSure;
	}

	@Transient
	public VardiyaGorev getVardiyaGorev() {
		return vardiyaGorev;
	}

	public void setVardiyaGorev(VardiyaGorev value) {

		this.vardiyaGorev = value;
	}

	@Transient
	public boolean isCalismayaBaslamadi() {
		boolean iseBaslamadi = PdksUtil.tarihKarsilastirNumeric(personel.getIseGirisTarihi(), vardiyaDate) == 1;
		return iseBaslamadi;
	}

	@Transient
	public String getAylikClassAdi(String anaClasss) {
		String classAd = "";
		Boolean ozelGorevVar = Boolean.FALSE;
		if (vardiyaDateStr.equals("20231212"))
			logger.debug("");
		if (vardiya != null && vardiya.getId() != null) {
			if (izin == null && !vardiya.isRadyasyonIzni()) {
				classAd = STYLE_CLASS_NORMAL_CALISMA;
				if (anaClasss != null && !anaClasss.equals(STYLE_CLASS_ODD))
					classAd = STYLE_CLASS_NORMAL_CALISMA_EVEN;
				if (vardiyaGorev != null && vardiyaGorev.getId() != null && vardiyaGorev.isOzelDurumYok() == false) {
					ozelGorevVar = Boolean.TRUE;
					if (vardiyaGorev.isOzelIstek())
						classAd = STYLE_CLASS_OZEL_ISTEK;
					else if (vardiyaGorev.isIstifa())
						classAd = STYLE_CLASS_OFF;
					else if (vardiyaGorev.isEgitim())
						classAd = STYLE_CLASS_EGITIM;
					else if (vardiyaGorev.isRaporIzni() || vardiyaGorev.isSutIzni())
						classAd = STYLE_CLASS_IZIN;
				} else if (vardiya.isIzin() || vardiya.isFMI())
					classAd = STYLE_CLASS_IZIN;
				else if (vardiya.isIcapVardiyasi())
					classAd = STYLE_CLASS_ICAP;
				else if (isTatilGunu() || (tatil != null && !tatil.isYarimGunMu()))
					classAd = STYLE_CLASS_HAFTA_TATIL;

			} else if (izin != null || (vardiya != null && vardiya.isRadyasyonIzni())) {
				classAd = STYLE_CLASS_IZIN;
			}
			if (!ayinGunu && !ozelGorevVar)
				classAd = STYLE_CLASS_DIGER_AY;
		} else {

			if (PdksUtil.hasStringValue(anaClasss) && (personel == null || personel.isCalisiyorGun(vardiyaDate) == false))
				classAd = STYLE_CLASS_OFF;
		}
		if (ayinGunu && this.isIzinli() == false && fiiliHesapla == false && (this.isVardiyaOnay() == false || hataliDurum))
			classAd = STYLE_CLASS_HATA;
		return classAd;

	}

	// @Transient
	// public String getAylikClassAdi() {
	// String classAd = getAylikClassAdi(null);
	// return classAd;
	// }

	@Transient
	public boolean isCalismayiBirakti() {
		boolean isiBirakti = (!isCalismayaBaslamadi()) && PdksUtil.tarihKarsilastirNumeric(vardiyaDate, personel.getSonCalismaTarihi()) == 1;
		return isiBirakti;
	}

	@Transient
	public boolean isCalisiyor() {
		boolean calisiyor = vardiyaDate != null && personel != null && personel.isCalisiyorGun(vardiyaDate);
		return calisiyor;
	}

	@Transient
	public boolean isKullaniciYetkili() {
		return kullaniciYetkili;
	}

	public void setKullaniciYetkili(boolean kullaniciYetkili) {
		this.kullaniciYetkili = kullaniciYetkili;
	}

	@Transient
	public String getVardiyaPlanAdi() {
		String str = getVardiyaAdi(this.vardiya);
		return str;
	}

	@Transient
	public String getVardiyaAdi(Vardiya vTemp) {
		String str = null;
		if (vTemp == null)
			vTemp = this.vardiya;
		if (vTemp != null) {
			str = vTemp.getKisaAdi();

			if (vTemp.isCalisma()) {
				if (this.vardiyaDate == null)
					this.vardiyaDate = new Date();
				VardiyaGun tmp = new VardiyaGun(this.personel, vTemp, this.vardiyaDate);
				tmp.setVardiyaZamani();
				if (vTemp.isCalisma()) {
					String pattern = PdksUtil.getSaatFormat();
					Vardiya tmpVardiya = tmp.getIslemVardiya();
					String ek = "";
					if (tmpVardiya.isSutIzniMi())
						ek = " - Süt İzni";
					else if (tmpVardiya.isSuaMi())
						ek = " - Şua";
					else if (tmpVardiya.isIcapVardiyasi())
						ek = " - İcap";
					else if (tmpVardiya.isGebelikMi())
						ek = " - Gebe";
					str = PdksUtil.convertToDateString(tmpVardiya.getVardiyaBasZaman(), pattern) + " - " + PdksUtil.convertToDateString(tmpVardiya.getVardiyaBitZaman(), pattern) + " ( " + vTemp.getKisaAdi() + ek + " ) ";
					try {
						str += " Net Süre : " + PdksUtil.numericValueFormatStr(tmpVardiya.getNetCalismaSuresi(), null);
					} catch (Exception e) {

					}
				}

				tmp = null;
			} else if (vTemp.isIcapVardiyasi()) {
				str += " - İcap";
			} else if (!(vTemp.isOff() || vTemp.isHaftaTatil()))
				str += " - " + vTemp.getAdi();
		}

		return str;
	}

	@Transient
	public boolean isRaporIzni() {
		boolean raporIzni = Boolean.FALSE;
		if (vardiya != null) {
			if (izin != null)
				raporIzni = izin.getIzinTipi().isRaporIzin();
		}

		return raporIzni;
	}

	@Transient
	public boolean isEkleIzni() {
		boolean raporIzni = Boolean.FALSE;
		if (vardiya != null) {
			if (izin != null)
				raporIzni = izin.getIzinTipi().isEkleCGS();
		}

		return raporIzni;
	}

	@Transient
	public boolean isGorevli() {
		boolean gorevli = Boolean.FALSE;
		if (vardiya != null && izin != null)
			gorevli = izin.getIzinTipi().isGorevli();

		return gorevli;
	}

	@Transient
	public boolean isSutIzni() {
		boolean raporIzni = Boolean.FALSE;
		if (vardiya != null) {
			if (izin == null) {
				raporIzni = vardiyaGorev != null && vardiyaGorev.isSutIzni();
			} else
				raporIzni = izin.getIzinTipi().isSutIzin();
		}

		return raporIzni;
	}

	@Transient
	public boolean isFiiliHesapla() {
		return fiiliHesapla;
	}

	public void setFiiliHesapla(boolean fiiliHesapla) {
		this.fiiliHesapla = fiiliHesapla;
	}

	@Transient
	public String fazlaMesaiTitle(User user) {
		String title = null;
		try {
			title = getTitle();
			boolean goster = false;
			if (title != null) {
				if (user != null)
					goster = user.isIK() || user.isAdmin() || user.isSistemYoneticisi();
				double fm = 0.0d;
				if (this.getFazlaMesailer() != null) {
					for (PersonelFazlaMesai personelFazlaMesai : this.getFazlaMesailer()) {
						if (personelFazlaMesai.isOnaylandi()) {
							if (!personelFazlaMesai.isBayram()) {
								fm += personelFazlaMesai.getFazlaMesaiSaati();
							}
						}
					}
				}
				if (fm > 0.0d)
					title += " FM : " + PdksUtil.numericValueFormatStr(fm, null);
				if (haftaCalismaSuresi > 0.0d)
					title += " HT : " + PdksUtil.numericValueFormatStr(haftaCalismaSuresi, null);
				if (goster && this.getIcapciMesaiSaat() > 0.0d)
					title += " ICP : " + PdksUtil.numericValueFormatStr(icapciMesaiSaat, null);

				if (getResmiTatilToplamSure() > 0.0d) {
					title += " RT : " + PdksUtil.numericValueFormatStr(getResmiTatilToplamSure(), null);

					if (goster && resmiTatilKanunenEklenenSure != null && resmiTatilKanunenEklenenSure > 0.0d)
						title += " KRT : " + PdksUtil.numericValueFormatStr(resmiTatilKanunenEklenenSure, null);
				}

			}
		} catch (Exception e) {
			logger.error("PDKS hata in : \n");
			e.printStackTrace();
			logger.error("PDKS hata out : " + e.getMessage());
		}

		return title;
	}

	@Transient
	public String getTitle() {
		String title = null;
		if (vardiyaDateStr.equals("20230408"))
			logger.debug("a");
		if (vardiya != null && !(this.getVardiyaGorev() != null && this.getVardiyaGorev().isIstifa())) {
			if (this.getIzin() == null && !vardiya.isRadyasyonIzni()) {
				if (vardiya.isCalisma()) {
					title = this.getVardiyaPlanAdi();
					if (this.getVardiyaGorev() != null) {
						if (this.getVardiyaGorev().getBolumKat() != null)
							title += " ( " + this.getVardiyaGorev().getBolumKat().getBolum().getAciklama() + " )";
						else if (this.getVardiyaGorev().getYeniGorevYeri() != null)
							title += " ( " + this.getVardiyaGorev().getYeniGorevYeri().getAciklama() + " )";
					}

				} else {
					title = this.getVardiya().getVardiyaAciklama();
				}
				if (this.getVardiyaGorev() != null && this.getVardiyaGorev().getId() != null) {
					if (this.getVardiyaGorev().isOzelIstek())
						title += " - Özel İstek ";
					else if (this.getVardiyaGorev().isEgitim())
						title += " - Eğitim ";
					else if (this.getVardiyaGorev().isRaporIzni())
						title += " - Rapor ";
					else if (this.getVardiyaGorev().isSutIzni())
						title += " - Süt İzni ";
					if (this.getVardiyaGorev().isShiftGorevli())
						title += " ( Shift Sorumlusu ) ";
				}

			} else {

				if (!vardiya.isRadyasyonIzni()) {
					title = this.getIzin().getIzinTipi().getIzinTipiTanim().getAciklama();
					try {
						PersonelIzin orjIzin = this.getIzin().getOrjIzin();
						if (vardiyaDate != null && orjIzin != null) {
							String pattern = PdksUtil.getDateFormat() + " H:mm";
							title += " : " + PdksUtil.convertToDateString(orjIzin.getBaslangicZamani(), pattern) + " - " + PdksUtil.convertToDateString(orjIzin.getBitisZamani(), pattern);
						}
					} catch (Exception e) {

					}
					if (this.getIzin() != null && vardiya.isIzin() == false)
						title += " { " + this.getVardiyaPlanAdi() + " }";
				} else
					title = vardiya.getAciklama();

			}
		}
		return title;
	}

	@Transient
	public String getFazlaMesaiOzelAciklama(boolean durum, String saat) {
		String aciklama = "";
		boolean istifa = vardiya != null && vardiyaGorev != null && vardiyaGorev.isIstifa();
		if (vardiya == null || istifa) {
			if (isAyinGunu() && (istifa || isCalismayiBirakti()))
				aciklama = "ISTIFA";
		} else if (vardiya != null && istifa == false) {
			Double calismaSure = getSaatDouble(saat);
			if (calismaSure != null && calismaSure.doubleValue() != 0.0d)
				aciklama = saat;
			else {
				if (izin != null) {
					if (isPazar())
						aciklama = vardiya.getKisaAdi();
					else
						try {
							aciklama = izin.getIzinTipi().getKisaAciklama();
						} catch (Exception e) {
							logger.error("PDKS hata in : \n");
							e.printStackTrace();
							logger.error("PDKS hata out : " + e.getMessage());
							aciklama = "";
						}

				} else {

					if (isSutIzni())
						aciklama = "Süt İzni";
					else if (isRaporIzni())
						aciklama = "Rapor";
					else if (vardiya.isRadyasyonIzni())
						aciklama = vardiya.getKisaAciklama();

					else if (vardiya.isCalisma()) {
						if (saat != null && saat.length() > 0)
							aciklama = saat;
						else
							aciklama = vardiya.getKisaAciklama();
					} else if (!vardiya.isIzin()) {
						aciklama = getHTveOFFAciklama();

					}

					else
						aciklama = vardiya.getKisaAdi();

					if (vardiyaGorev != null && ((durum && vardiyaGorev.isOzelDurumYok() == false) || vardiyaGorev.getBolumKat() != null || vardiyaGorev.getYeniGorevYeri() != null)) {
						String ekle = (vardiyaGorev.getYeniGorevYeri() != null ? vardiyaGorev.getYeniGorevYeri().getKodu() : "");
						if (vardiyaGorev.getBolumKat() != null)
							ekle = vardiyaGorev.getBolumKat().getKodu();
						if (durum) {
							if (this.getVardiyaGorev().isOzelIstek())
								ekle += (!PdksUtil.hasStringValue(ekle) ? "" : " - ") + "Ö";
							else if (this.getVardiyaGorev().isEgitim())
								ekle += (!PdksUtil.hasStringValue(ekle) ? "" : " - ") + "E";

						}
						aciklama = aciklama + " (" + ekle + " )";
						ekle = null;
					}
				}
			}

		}

		return aciklama;
	}

	private Double getSaatDouble(String saat) {
		Double calismaSure = null;
		try {
			if (saat != null) {
				String saatStr = saat;
				if (saatStr.indexOf(",") > 0)
					saatStr = PdksUtil.replaceAll(saat, ",", ".");
				calismaSure = Double.parseDouble(saatStr);
			}
		} catch (Exception e) {
			calismaSure = null;
		}
		return calismaSure;
	}

	@Transient
	public String getOzelAciklama(boolean durum) {
		String aciklama = "";
		boolean istifa = vardiya != null && vardiyaGorev != null && vardiyaGorev.isIstifa();
		if (vardiyaDateStr.equals("20241117"))
			logger.debug("");
		if (vardiya == null || istifa) {
			if (isAyinGunu() && (istifa || isCalismayiBirakti()))
				aciklama = "ISTIFA";
		} else if (vardiya != null && istifa == false) {
			if (izin != null) {
				IzinTipi izinTipi = izin.getIzinTipi();
				boolean haftaTatilDurum = false;
				if (izinHaftaTatilDurum != null) {
					if (izinHaftaTatilDurum)
						haftaTatilDurum = true;
					else if (izinTipi.isTakvimGunuMu() == false && izinTipi.isHTDahil() == false)
						haftaTatilDurum = true;
				}
				if (haftaTatilDurum && izinTipi.isHTDahil() == false) {
					aciklama = ".";
				} else
					try {
						aciklama = izinTipi.getKisaAciklama();
					} catch (Exception e) {
						logger.error("PDKS hata in : \n");
						e.printStackTrace();
						logger.error("PDKS hata out : " + e.getMessage());
						aciklama = "";
					}

			} else {
				if (isSutIzni())
					aciklama = "Süt İzni";
				else if (isRaporIzni())
					aciklama = "Rapor";
				else if (vardiya.isRadyasyonIzni())
					aciklama = vardiya.getKisaAciklama();

				else if (vardiya.isCalisma()) {
					aciklama = vardiya.getKisaAciklama();
				} else if (!vardiya.isIzin()) {
					aciklama = getHTveOFFAciklama();
				} else
					aciklama = vardiya.getKisaAdi();

				if (vardiyaGorev != null) {
					if ((durum && vardiyaGorev.isOzelDurumYok() == false) || vardiyaGorev.getBolumKat() != null || vardiyaGorev.getYeniGorevYeri() != null) {
						String ekle = (vardiyaGorev.getYeniGorevYeri() != null ? vardiyaGorev.getYeniGorevYeri().getKodu() : "");
						if (vardiyaGorev.getBolumKat() != null)
							ekle = vardiyaGorev.getBolumKat().getKodu();
						if (durum) {
							if (this.getVardiyaGorev().isOzelIstek())
								ekle += (!PdksUtil.hasStringValue(ekle) ? "" : " - ") + "Ö";
							else if (this.getVardiyaGorev().isEgitim())
								ekle += (!PdksUtil.hasStringValue(ekle) ? "" : " - ") + "E";

						}
						if (vardiyaGorev.isShiftGorevli())
							ekle += " * ";
						aciklama = aciklama + " (" + ekle + " )";

						ekle = null;
					} else if (vardiyaGorev.isShiftGorevli())
						aciklama = aciklama + " ( * )";
				}
			}
		}

		return aciklama;
	}

	/**
	 * @return
	 */
	@Transient
	private String getHTveOFFAciklama() {
		String aciklama = "";
		if (vardiya != null) {
			aciklama = ".";
			if (!vardiya.isOff())
				aciklama = vardiya.getKisaAdi();
		}
		return aciklama;
	}

	@Transient
	public String getAciklama() {
		String aciklama = getOzelAciklama(false);
		return aciklama;
	}

	@Transient
	public boolean isHataliDurum() {
		return hataliDurum;
	}

	public void setHataliDurum(boolean hataliDurum) {
		if (this.getVardiyaDateStr().endsWith("0606")) {
			logger.debug(hataliDurum);
		}
		this.hataliDurum = hataliDurum;
	}

	@Transient
	public List<String> getLinkAdresler() {

		return linkAdresler;
	}

	@Transient
	public void addLinkAdresler(String value) {
		if (PdksUtil.hasStringValue(value)) {
			if (linkAdresler == null)
				linkAdresler = new ArrayList<String>();
			if (!linkAdresler.contains(value))
				linkAdresler.add(value);

		}
	}

	public void setLinkAdresler(List<String> linkAdresler) {
		this.linkAdresler = linkAdresler;

	}

	@Transient
	public String getLinkAdresHtml() {
		String adres = null;
		if (linkAdresler != null) {
			StringBuilder sb = new StringBuilder();
			if (linkAdresler.size() > 1)
				sb.append("<B>Uyarılar</B></br>");
			for (String string : linkAdresler)
				if (string != null)
					sb.append("</br>" + string);
			adres = sb.toString();
			sb = null;
		}

		return adres;
	}

	@Transient
	public boolean isZamanGuncelle() {
		return zamanGuncelle;
	}

	public void setZamanGuncelle(boolean zamanGuncelle) {
		this.zamanGuncelle = zamanGuncelle;
	}

	@Transient
	public boolean isDonemAcik() {
		return donemAcik;
	}

	public void setDonemAcik(boolean value) {
		if (value && this.getVardiyaDateStr().endsWith("0901"))
			logger.debug("");
		this.donemAcik = value;
	}

	@Transient
	private boolean helpPersonel(Personel personel) {
		return personel != null && gorevliPersonelMap != null && gorevliPersonelMap.containsKey(personel.getPdksSicilNo());

	}

	@Transient
	public boolean isCalisan() {
		boolean calisan = false;
		if (this.getVardiya() != null) {
			calisan = this.isKullaniciYetkili() || (this.getIzin() != null && !helpPersonel(this.getPersonel()));
		}
		return calisan;
	}

	@Transient
	public HashMap<String, Personel> getGorevliPersonelMap() {
		return gorevliPersonelMap;
	}

	public void setGorevliPersonelMap(HashMap<String, Personel> gorevliPersonelMap) {
		this.gorevliPersonelMap = gorevliPersonelMap;
	}

	@Transient
	public double getGecenAyResmiTatilSure() {
		return gecenAyResmiTatilSure;
	}

	public void setGecenAyResmiTatilSure(double value) {
		if (value != 0.0d) {
			if (vardiyaDateStr.endsWith("0609"))
				logger.debug(value);
		}

		this.gecenAyResmiTatilSure = value;
	}

	@Transient
	public boolean isOnayli() {
		return onayli;
	}

	public void setOnayli(boolean onayli) {
		this.onayli = onayli;
	}

	@Transient
	public String getPlanKey() {
		String key = (personel != null ? "perId=" + personel.getId() : "");
		if (vardiyaDate != null) {
			if (personel != null)
				key += "&";
			key += "tarih=" + PdksUtil.convertToDateString(vardiyaDate, "yyyyMMdd");
		}
		String planKey = PdksUtil.getEncodeStringByBase64(key);
		return planKey;
	}

	@Transient
	public void hareketIcindekiIzinlereHareketEkle() {
		String pattern = PdksUtil.getDateFormat() + " H:mm";
		boolean güncelle = Boolean.FALSE;
		ArrayList<HareketKGS> yeniHareketler = new ArrayList<HareketKGS>(), yeniGirisHareketler = new ArrayList<HareketKGS>(), yeniCikisHareketler = new ArrayList<HareketKGS>();
		for (int i = 0; i < this.getGirisHareketleri().size(); i++) {
			HareketKGS orjHareketGiris = this.getGirisHareketleri().get(i), orjHareketCikis = this.getCikisHareketleri().get(i);
			for (PersonelIzin personelIzin : this.getIzinler()) {
				yeniHareketler.add(orjHareketGiris);
				yeniGirisHareketler.add(orjHareketGiris);
				if (personelIzin.getBaslangicZamani().getTime() >= orjHareketGiris.getZaman().getTime() && personelIzin.getBitisZamani().getTime() <= orjHareketCikis.getZaman().getTime()) {
					HareketKGS yeniHareketGiris = (HareketKGS) orjHareketGiris.clone(), yeniHareketCikis = (HareketKGS) orjHareketCikis.clone();
					yeniHareketGiris.setId(null);
					yeniHareketGiris.setZaman(personelIzin.getBitisZamani());
					yeniHareketCikis.setId(null);
					yeniHareketCikis.setZaman(personelIzin.getBaslangicZamani());
					yeniCikisHareketler.add(yeniHareketCikis);
					yeniGirisHareketler.add(yeniHareketGiris);
					yeniHareketler.add(yeniHareketCikis);
					yeniHareketler.add(yeniHareketGiris);
					güncelle = Boolean.TRUE;
					PdksUtil.addMessageWarn(personelIzin.getIzinSahibi().getPdksSicilNo() + " " + personelIzin.getIzinSahibi().getAdSoyad() + " " + personelIzin.getIzinTipi().getIzinTipiTanim().getAciklama() + " için " + PdksUtil.convertToDateString(personelIzin.getBaslangicZamani(), pattern)
							+ " - " + PdksUtil.convertToDateString(personelIzin.getBitisZamani(), pattern) + " çıkış ve giriş kayıtları girilmelidir!");
				}
				yeniHareketler.add(orjHareketCikis);
				yeniCikisHareketler.add(orjHareketCikis);
			}
		}
		if (!güncelle) {
			yeniHareketler = null;
			yeniGirisHareketler = null;
			yeniCikisHareketler = null;
		} else {
			this.setHareketler(yeniHareketler);
			this.setGirisHareketleri(yeniGirisHareketler);
			this.setCikisHareketleri(yeniCikisHareketler);
		}
	}

	@Transient
	public boolean isZamanGelmedi() {
		return zamanGelmedi;
	}

	public void setZamanGelmedi(boolean value) {
		if (value)
			logger.debug(this.getVardiyaKeyStr());
		this.zamanGelmedi = value;
	}

	@Transient
	public boolean isIslendi() {
		return islendi;
	}

	public void setIslendi(boolean islendi) {
		this.islendi = islendi;
	}

	public void addGecenAyResmiTatilSure(double value) {
		if (value != 0.0d) {
			if (vardiyaDateStr.endsWith("0609"))
				logger.debug(value);
		}

		this.gecenAyResmiTatilSure += value;
	}

	@Transient
	public double getBayramCalismaSuresi() {
		return bayramCalismaSuresi;
	}

	public void setBayramCalismaSuresi(double value) {
		if (value > 0.0d)
			logger.debug(value);
		this.bayramCalismaSuresi = value;
	}

	@Transient
	public void addBayramCalismaSuresi(double value) {
		if (value != 0.0d)
			logger.debug(value);
		bayramCalismaSuresi += value;
	}

	@Transient
	public boolean isAksamVardiyaMaxCalismaVar() {
		boolean aksamVardiyaMaxCalismaVar = false;
		if (vardiya != null)
			aksamVardiyaMaxCalismaVar = vardiya.isAksamVardiyaMaxCalismaDurum();
		return aksamVardiyaMaxCalismaVar;
	}

	@Transient
	public double getCalisilmayanAksamSure() {
		return calisilmayanAksamSure;
	}

	public void setCalisilmayanAksamSure(double calisilmayanAksamSure) {
		this.calisilmayanAksamSure = calisilmayanAksamSure;
	}

	@Transient
	public String getSortKey() {
		String sortKey = this.getPersonel().getSirket().getAd() + (this.getPersonel().getTesis() != null ? "_" + this.getPersonel().getTesis().getAciklama() : "") + "_" + this.getPersonel().getAdSoyad() + "_" + this.getVardiyaKeyStr();
		return sortKey;
	}

	@Transient
	public String getSortBolumKey() {
		Personel yonetici = this.getPersonel().getPdksYonetici();
		Sirket sirket = this.getPersonel().getSirket();
		Long departmanId = null, sirketId = null;
		String sirketIdStr = null;
		if (sirket != null) {
			Departman departman = sirket.getDepartman();
			departmanId = departman != null ? departman.getId() : null;
			if (sirket.getSirketGrup() != null)
				sirketId = -sirket.getSirketGrup().getId();
			else
				sirketId = sirket.getId();
		}
		if (departmanId == null)
			departmanId = 0L;
		if (sirketId != null)
			sirketIdStr = sirketId > 0L ? "S" + sirketId : "G" + (-sirketId);
		if (sirketIdStr == null)
			sirketIdStr = "";
		Tanim bolum = this.getPersonel().getEkSaha3(), altBolum = this.getPersonel().getEkSaha4();
		CalismaModeli calismaModeli = this.getPersonel().getCalismaModeli();
		String sortKey = departmanId + "_" + sirketIdStr + "_" + (yonetici != null ? "_" + yonetici.getAdSoyad() : "") + "_" + (bolum != null ? "_" + bolum.getAciklama() : "") + "_" + (calismaModeli != null ? "_" + calismaModeli.getOzelAciklama() : "");
		sortKey += "_" + (altBolum != null ? "_" + altBolum.getAciklama() : "") + "_" + this.getPersonel().getAdSoyad() + "_" + this.getVardiyaKeyStr();
		return sortKey;
	}

	@Transient
	public double getAksamVardiyaSaatSayisi() {
		return aksamVardiyaSaatSayisi;
	}

	public void setAksamVardiyaSaatSayisi(double value) {
		if (value > 0) {
			logger.debug(value);
		}
		this.aksamVardiyaSaatSayisi = value;
	}

	public void addAksamVardiyaSaatSayisi(double vale) {
		if (vale > 0.0d)
			this.aksamVardiyaSaatSayisi += vale;
	}

	@Transient
	public List<FazlaMesaiTalep> getFazlaMesaiTalepler() {
		return fazlaMesaiTalepler;
	}

	public void setFazlaMesaiTalepler(List<FazlaMesaiTalep> fazlaMesaiTalepler) {
		this.fazlaMesaiTalepler = fazlaMesaiTalepler;
	}

	@Transient
	public void saklaVardiya() {
		Vardiya vardiyaKopya = null;
		if (vardiya != null) {
			vardiyaKopya = (Vardiya) vardiya.clone();
			vardiyaKopya.setKopya(Boolean.TRUE);
		}

		this.eskiVardiya = vardiyaKopya;
	}

	@Transient
	public Vardiya getEskiVardiya() {
		return eskiVardiya;
	}

	public void setEskiVardiya(Vardiya eskiVardiya) {
		this.eskiVardiya = eskiVardiya;
	}

	public static boolean isHaftaTatilDurum() {
		return haftaTatilDurum;
	}

	public static void setHaftaTatilDurum(boolean haftaTatilDurum) {
		VardiyaGun.haftaTatilDurum = haftaTatilDurum;
	}

	@Transient
	public Boolean getFazlaMesaiOnayla() {
		return fazlaMesaiOnayla;
	}

	public void setFazlaMesaiOnayla(Boolean value) {
		if (vardiyaDateStr.endsWith("01"))
			logger.debug(vardiyaDateStr + " " + value);
		this.fazlaMesaiOnayla = value;
	}

	@Transient
	public boolean isAyrikHareketVar() {
		return ayrikHareketVar;
	}

	public void setAyrikHareketVar(boolean ayrikHareketVar) {
		this.ayrikHareketVar = ayrikHareketVar;
	}

	@Transient
	public CalismaModeli getCalismaModeli() {
		return calismaModeli;
	}

	public void setCalismaModeli(CalismaModeli value) {
		if (value != null) {
			// if (value.isArgemi()) {
			// this.yarimYuvarla = -1;
			// this.fazlaMesaiYuvarla = -1;
			// }
		}
		this.calismaModeli = value;
	}

	@Transient
	public VardiyaSaat getVardiyaSaatDB() {
		return vardiyaSaatDB;
	}

	public void setVardiyaSaatDB(VardiyaSaat value) {

		this.vardiyaSaatDB = value;
	}

	@Transient
	public VardiyaGun getOncekiVardiyaGun() {
		return oncekiVardiyaGun;
	}

	public void setOncekiVardiyaGun(VardiyaGun oncekiVardiyaGun) {
		this.oncekiVardiyaGun = oncekiVardiyaGun;
	}

	@Transient
	public Vardiya getOncekiVardiya() {
		return oncekiVardiya;
	}

	public void setOncekiVardiya(Vardiya oncekiVardiya) {
		this.oncekiVardiya = oncekiVardiya;
	}

	@Transient
	public VardiyaGun getSonrakiVardiyaGun() {
		return sonrakiVardiyaGun;
	}

	public void setSonrakiVardiyaGun(VardiyaGun sonrakiVardiyaGun) {
		this.sonrakiVardiyaGun = sonrakiVardiyaGun;
	}

	@Transient
	public String getStyle() {
		return style;
	}

	public void setStyle(String style) {
		this.style = style;
	}

	@Transient
	public boolean isFazlaMesaiTalepOnayliDurum() {
		return fazlaMesaiTalepOnayliDurum;
	}

	public void setFazlaMesaiTalepOnayliDurum(boolean value) {
		if (vardiyaDateStr.endsWith("01"))
			logger.debug("" + value);
		this.fazlaMesaiTalepOnayliDurum = value;
	}

	@Transient
	public int getBeklemeSuresi() {
		return beklemeSuresi;
	}

	public void setBeklemeSuresi(int beklemeSuresi) {
		this.beklemeSuresi = beklemeSuresi;
	}

	@Transient
	public Double getCalismaSuaSaati() {
		return calismaSuaSaati;
	}

	public void setCalismaSuaSaati(Double calismaSuaSaati) {
		this.calismaSuaSaati = calismaSuaSaati;
	}

	@Transient
	public String getManuelGirisHTML() {
		return manuelGirisHTML;
	}

	public void setManuelGirisHTML(String manuelGirisHTML) {
		this.manuelGirisHTML = manuelGirisHTML;
	}

	@Transient
	public int getYarimYuvarla() {
		if (this.getVardiyaDateStr().endsWith("1214"))
			logger.debug(yarimYuvarla);

		if (calismaModeli != null && calismaModeli.getGunlukSaatKatSayi() != 1)
			yarimYuvarla = -1;
		return yarimYuvarla;
	}

	public void setYarimYuvarla(int value) {
		if (this.getVardiyaDateStr().endsWith("1214")) {
			logger.debug(value);
		}
		if (calismaModeli == null || (calismaModeli.getGunlukSaatKatSayi() == 1)) {
			this.yarimYuvarla = value;
			this.fazlaMesaiYuvarla = value;
		} else {
			this.yarimYuvarla = -1;
			this.fazlaMesaiYuvarla = -1;
		}
	}

	@Transient
	public Integer getOffFazlaMesaiBasDakika() {
		return offFazlaMesaiBasDakika;
	}

	public void setOffFazlaMesaiBasDakika(Integer offFazlaMesaiBasDakika) {
		this.offFazlaMesaiBasDakika = offFazlaMesaiBasDakika;
	}

	@Transient
	public Integer getHaftaTatiliFazlaMesaiBasDakika() {
		return haftaTatiliFazlaMesaiBasDakika;
	}

	public void setHaftaTatiliFazlaMesaiBasDakika(Integer haftaTatiliFazlaMesaiBasDakika) {
		this.haftaTatiliFazlaMesaiBasDakika = haftaTatiliFazlaMesaiBasDakika;
	}

	@Transient
	public String getStyleGun() {
		String style = "";
		if (vardiya != null && vardiya.getId() != null) {
			if (ayinGunu)
				style = ";font-weight: bold;";
			else {
				style = ";color:red;";
				if (donemStr != null && vardiyaDateStr != null) {
					if (vardiyaDateStr.compareTo(donemStr + "01") == 1) {
						style = ";color:orange;";
					}
				}
			}

		}

		return style;
	}

	@Transient
	public BigDecimal getKatSayi(Integer tipi) {
		BigDecimal katSayi = null;
		try {
			if (tipi != null && katSayiMap != null) {
				if (katSayiMap.containsKey(tipi))
					katSayi = katSayiMap.get(tipi);
			}
		} catch (Exception e) {
			katSayi = null;
		}
		return katSayi;
	}

	@Transient
	public double getIcapSaat() {
		PuantajKatSayiTipi katSayi = vardiya == null || vardiya.isCalisma() ? PuantajKatSayiTipi.GUN_ICAP_NORMAL : PuantajKatSayiTipi.GUN_ICAP_TATIL;
		BigDecimal value = getKatSayi(katSayi.value());
		double sure = value != null ? value.doubleValue() : 0.0d;
		return sure;
	}

	@Transient
	public double getIcapKatSayi() {
		BigDecimal value = getKatSayi(PuantajKatSayiTipi.GUN_ICAP_KATSAYI.value());
		double sure = value != null ? value.doubleValue() : 0.0d;
		return sure;
	}

	@Transient
	public Boolean getPlanSaatGebeSaatiKontrolEt() {
		boolean kontrolDurum = false;
		if (isGebeMi()) {
			BigDecimal value = getKatSayi(PuantajKatSayiTipi.GUN_GEBE_PLAN_KONTROL_ETME.value());
			kontrolDurum = value == null || value.intValue() == 0;
		}
		return kontrolDurum;
	}

	@Transient
	public Double getPlanSaatSutIzinSaati() {
		Double value = null;
		if (isSutIzni()) {
			BigDecimal deger = getKatSayi(PuantajKatSayiTipi.GUN_SUT_IZIN_PLAN_KONTROL_ETME.value());
			if (deger != null)
				value = deger.doubleValue();
		}
		return value;
	}

	@Transient
	public HashMap<Integer, BigDecimal> getKatSayiMap() {
		return katSayiMap;
	}

	public void setKatSayiMap(HashMap<Integer, BigDecimal> katSayiMap) {
		this.katSayiMap = katSayiMap;
	}

	@Transient
	public String getDonemStr() {
		return donemStr;
	}

	public void setDonemStr(String donemStr) {
		this.donemStr = donemStr;
	}

	// SAAT_CALISAN_NORMAL_GUN(91), SAAT_CALISAN_IZIN_GUN(92), SAAT_CALISAN_HAFTA_TATIL(93), SAAT_CALISAN_RESMI_TATIL(
	@Transient
	public double getSaatCalisanNormalGunKatsayisi() {
		double katSayi = 0.0d;
		if (ayinGunu) {
			BigDecimal decimal = getKatSayi(PuantajKatSayiTipi.GUN_SAAT_CALISAN_NORMAL_GUN.value());
			katSayi = decimal != null ? decimal.doubleValue() : 9.0d;
		}
		return katSayi;
	}

	@Transient
	public double getSaatCalisanIzinGunKatsayisi() {
		double katSayi = 0.0d;
		if (ayinGunu) {
			BigDecimal decimal = getKatSayi(PuantajKatSayiTipi.GUN_SAAT_CALISAN_IZIN_GUN.value());

			katSayi = decimal != null ? decimal.doubleValue() : 9.0d;
		}
		return katSayi;
	}

	@Transient
	public double getSaatCalisanHaftaTatilKatsayisi() {
		double katSayi = 0.0d;
		if (ayinGunu) {
			BigDecimal decimal = getKatSayi(PuantajKatSayiTipi.GUN_SAAT_CALISAN_HAFTA_TATIL.value());
			katSayi = decimal != null ? decimal.doubleValue() : 7.5d;
		}
		return katSayi;
	}

	@Transient
	public double getSaatCalisanResmiTatilKatsayisi() {
		double katSayi = 0.0d;
		if (ayinGunu) {
			BigDecimal decimal = getKatSayi(PuantajKatSayiTipi.GUN_SAAT_CALISAN_RESMI_TATIL.value());
			katSayi = decimal != null ? decimal.doubleValue() : 7.5d;
		}
		return katSayi;
	}

	@Transient
	public double getSaatCalisanGunlukKatsayisi() {
		double katSayi = 0.0d;
		if (ayinGunu) {
			BigDecimal decimal = getKatSayi(PuantajKatSayiTipi.GUN_SAAT_CALISAN_GUN.value());
			katSayi = decimal != null ? decimal.doubleValue() : 7.5d;
		}
		return katSayi;
	}

	@Transient
	public double getSaatCalisanArifeNormalKatsayisi() {
		double katSayi = 0.0d;
		if (ayinGunu) {
			BigDecimal decimal = getKatSayi(PuantajKatSayiTipi.GUN_SAAT_CALISAN_ARIFE_NORMAL_SAAT.value());
			katSayi = decimal != null ? decimal.doubleValue() : 3.75d;
		}
		return katSayi;
	}

	@Transient
	public double getSaatCalisanArifeTatilKatsayisi() {
		double katSayi = 0.0d;
		if (ayinGunu) {
			BigDecimal decimal = getKatSayi(PuantajKatSayiTipi.GUN_SAAT_CALISAN_ARIFE_TATIL_SAAT.value());
			katSayi = decimal != null ? decimal.doubleValue() : 3.75d;
		}
		return katSayi;
	}

	@Transient
	public boolean isFazlaMesaiTalepDurum() {
		if (!fazlaMesaiTalepDurum && izin == null && ayinGunu) {
			BigDecimal decimal = getKatSayi(PuantajKatSayiTipi.GUN_FMT_DURUM.value());
			fazlaMesaiTalepDurum = decimal != null && decimal.intValue() > 0;
		}
		return fazlaMesaiTalepDurum;
	}

	public void setFazlaMesaiTalepDurum(boolean fazlaMesaiTalepDurum) {
		this.fazlaMesaiTalepDurum = fazlaMesaiTalepDurum;
	}

	@Transient
	public Personel getPdksPersonel() {
		return personel;
	}

	@Transient
	public Boolean getIzinHaftaTatilDurum() {
		return izinHaftaTatilDurum;
	}

	public void setIzinHaftaTatilDurum(Boolean izinHaftaTatilDurum) {
		this.izinHaftaTatilDurum = izinHaftaTatilDurum;
	}

	@Transient
	public boolean isYemekHesabiSureEkle() {
		BigDecimal decimal = getKatSayi(PuantajKatSayiTipi.GUN_YEMEK_SURE_EKLE_DURUM.value());
		boolean tatilYemekHesabiSureEkle = decimal != null && decimal.intValue() > 0;
		return tatilYemekHesabiSureEkle;
	}

	@Transient
	public List<YemekIzin> getYemekList() {
		if (yemekList == null)
			yemekList = new ArrayList<YemekIzin>();
		return yemekList;
	}

	public void setYemekList(List<YemekIzin> yemekList) {
		this.yemekList = yemekList;
	}

	@Transient
	public boolean isAyarlamaBitti() {
		return ayarlamaBitti;
	}

	public void setAyarlamaBitti(boolean ayarlamaBitti) {
		this.ayarlamaBitti = ayarlamaBitti;
	}

	@Transient
	public double getAksamKatSayisi() {
		return aksamKatSayisi;
	}

	public void setAksamKatSayisi(double value) {
		if (value != 0.0d)
			logger.debug(value);
		this.aksamKatSayisi = value;
	}

	@Transient
	public double getYasalMaxSure() {
		return yasalMaxSure;
	}

	public void setYasalMaxSure(double yasalMaxSure) {
		if (this.isFcsDahil())
			this.yasalMaxSure = yasalMaxSure;
	}

	@Transient
	public boolean isFcsDahil() {
		boolean fcsDahil = false;
		if (vardiya != null)
			fcsDahil = vardiya.getFcsHaric() == null || vardiya.getFcsHaric().booleanValue() == false;

		return fcsDahil;
	}

	@Transient
	public boolean isPlanHareketEkle() {
		return planHareketEkle;
	}

	public void setPlanHareketEkle(boolean planHareketEkle) {
		this.planHareketEkle = planHareketEkle;
	}

	@Transient
	public boolean isGebeMi() {
		return gebeMi;
	}

	public void setGebeMi(boolean gebeMi) {
		this.gebeMi = gebeMi;
	}

	@Transient
	public boolean isSutIzniVar() {
		return sutIzniVar;
	}

	public void setSutIzniVar(boolean sutIzniVar) {
		this.sutIzniVar = sutIzniVar;
	}

	@Transient
	public PersonelDonemselDurum getSutIzniPersonelDonemselDurum() {
		PersonelDonemselDurum sutIzniPersonelDonemselDurum = donemselDurumMap.containsKey(PersonelDurumTipi.SUT_IZNI) ? donemselDurumMap.get(PersonelDurumTipi.SUT_IZNI) : null;
		return sutIzniPersonelDonemselDurum;
	}

	public void setSutIzniPersonelDonemselDurum(PersonelDonemselDurum value) {
		donemselDurumMap.put(PersonelDurumTipi.SUT_IZNI, value);
	}

	@Transient
	public boolean isSutIzniPersonelDonemselDurum() {
		PersonelDonemselDurum sutIzniPersonelDonemselDurum = donemselDurumMap.containsKey(PersonelDurumTipi.SUT_IZNI) ? donemselDurumMap.get(PersonelDurumTipi.SUT_IZNI) : null;
		return sutIzniPersonelDonemselDurum != null && sutIzniPersonelDonemselDurum.isSutIzni();
	}

	@Transient
	public Boolean getIsAramaIzmiPersonelDonemselDurum() {
		PersonelDonemselDurum isAramaPersonelDonemselDurum = donemselDurumMap.containsKey(PersonelDurumTipi.IS_ARAMA_IZNI) ? donemselDurumMap.get(PersonelDurumTipi.IS_ARAMA_IZNI) : null;
		return isAramaPersonelDonemselDurum != null && isAramaPersonelDonemselDurum.getIsAramaIzni();
	}

	@Transient
	public PersonelDonemselDurum getGebePersonelDonemselDurum() {
		PersonelDonemselDurum gebePersonelDonemselDurum = donemselDurumMap.containsKey(PersonelDurumTipi.GEBE) ? donemselDurumMap.get(PersonelDurumTipi.GEBE) : null;
		return gebePersonelDonemselDurum;
	}

	public void setGebePersonelDonemselDurum(PersonelDonemselDurum value) {
		donemselDurumMap.put(PersonelDurumTipi.GEBE, value);
	}

	@Transient
	public PersonelDonemselDurum getIsAramaPersonelDonemselDurum() {
		PersonelDonemselDurum isAramaPersonelDonemselDurum = donemselDurumMap.containsKey(PersonelDurumTipi.IS_ARAMA_IZNI) ? donemselDurumMap.get(PersonelDurumTipi.IS_ARAMA_IZNI) : null;
		return isAramaPersonelDonemselDurum;
	}

	public void setIsAramaPersonelDonemselDurum(PersonelDonemselDurum value) {
		donemselDurumMap.put(PersonelDurumTipi.IS_ARAMA_IZNI, value);
	}

	@Transient
	public boolean isGebePersonelDonemselDurum() {
		PersonelDonemselDurum gebePersonelDonemselDurum = donemselDurumMap.containsKey(PersonelDurumTipi.GEBE) ? donemselDurumMap.get(PersonelDurumTipi.GEBE) : null;
		return gebePersonelDonemselDurum != null && gebePersonelDonemselDurum.isGebe();
	}

	@Transient
	public HashMap<PersonelDurumTipi, PersonelDonemselDurum> getDonemselDurumMap() {
		return donemselDurumMap;
	}

	public void setDonemselDurumMap(HashMap<PersonelDurumTipi, PersonelDonemselDurum> donemselDurumMap) {
		this.donemselDurumMap = donemselDurumMap;
	}

	@Transient
	public ArrayList<HareketKGS> getGecersizHareketler() {
		return gecersizHareketler;
	}

	public void setGecersizHareketler(ArrayList<HareketKGS> gecersizHareketler) {
		this.gecersizHareketler = gecersizHareketler;
	}

	public void addGecersizHareketler(HareketKGS hareketKGS) {
		if (ayinGunu && hareketKGS.getId() != null && hareketKGS.getId().startsWith(HareketKGS.AYRIK_HAREKET) == false && hareketKGS.getId().startsWith(HareketKGS.GIRIS_ISLEM_YAPAN_SIRKET_KGS)) {
			if (gecersizHareketler == null)
				gecersizHareketler = new ArrayList<HareketKGS>();
			// hareketKGS.setDurum(HareketKGS.DURUM_BLOKE);
			gecersizHareketler.add(hareketKGS);
			logger.debug(this.getVardiyaKeyStr() + " " + hareketKGS.getId() + " " + gecersizHareketler.size());
		}

	}

	@Transient
	public ArrayList<HareketKGS> getSonrakiGunHareketler() {
		return sonrakiGunHareketler;
	}

	public void setSonrakiGunHareketler(ArrayList<HareketKGS> sonrakiGunHareketler) {
		this.sonrakiGunHareketler = sonrakiGunHareketler;
	}

	@Transient
	public boolean isBayramAyir() {
		return bayramAyir;
	}

	public void setBayramAyir(boolean bayramAyir) {
		this.bayramAyir = bayramAyir;
	}

	@Transient
	public ArrayList<HareketKGS> getGecerliHareketler() {
		return gecerliHareketler;
	}

	public void setGecerliHareketler(ArrayList<HareketKGS> gecerliHareketler) {
		this.gecerliHareketler = gecerliHareketler;
	}

	@Transient
	public boolean isGecmisHataliDurum() {
		return gecmisHataliDurum;
	}

	public void setGecmisHataliDurum(boolean gecmisHataliDurum) {
		this.gecmisHataliDurum = gecmisHataliDurum;
	}

	@Transient
	public int getFazlaMesaiYuvarla() {
		return fazlaMesaiYuvarla;
	}

	public void setFazlaMesaiYuvarla(int fazlaMesaiYuvarla) {
		if (calismaModeli == null || calismaModeli.isArgemi() == false)
			this.fazlaMesaiYuvarla = fazlaMesaiYuvarla;

	}

	public static Date getSaniyeYuvarlaZaman() {
		return saniyeYuvarlaZaman;
	}

	public static void setSaniyeYuvarlaZaman(Date saniyeYuvarlaZaman) {
		VardiyaGun.saniyeYuvarlaZaman = saniyeYuvarlaZaman;
	}

	@Transient
	public boolean isIslemVardiyaVar() {
		return islemVardiya != null && islemVardiya.getId() != null;
	}

	@Transient
	public boolean isCihazZamanSaniyeSifirla() {
		return cihazZamanSaniyeSifirla;
	}

	public void setCihazZamanSaniyeSifirla(boolean cihazZamanSaniyeSifirla) {
		this.cihazZamanSaniyeSifirla = cihazZamanSaniyeSifirla;
	}

	@Transient
	public Double getResmiTatilKanunenEklenenSure() {
		return resmiTatilKanunenEklenenSure;
	}

	public void setResmiTatilKanunenEklenenSure(Double resmiTatilKanunenEklenenSure) {
		this.resmiTatilKanunenEklenenSure = resmiTatilKanunenEklenenSure;
	}

	@Transient
	public List<PersonelFazlaMesai> getHataliFazlaMesailer() {
		return hataliFazlaMesailer;
	}

	@Transient
	public String getTalepDurum() {
		String talepDurum = "left_16.png";
		if (fazlaMesaiTalepler != null) {
			int onaylandi = 0, onaylanmadi = 0, onayBekliyor = 0;
			for (FazlaMesaiTalep fmt : fazlaMesaiTalepler) {
				if (fmt.getOnayDurumu() == FazlaMesaiTalep.ONAY_DURUM_ISLEM_YAPILMADI)
					++onayBekliyor;
				else if (fmt.getOnayDurumu() == FazlaMesaiTalep.ONAY_DURUM_ONAYLANDI)
					++onaylandi;
				else if (fmt.getOnayDurumu() == FazlaMesaiTalep.ONAY_DURUM_RED)
					++onaylanmadi;

			}
			if (onayBekliyor > 0)
				talepDurum = "starYellow.png";
			else if (onaylandi > 0)
				talepDurum = "starGreen.png";
			else if (onaylanmadi > 0)
				talepDurum = "starRed.png";
		}
		return talepDurum;

	}

	/**
	 * @param pfm
	 */
	public void addHataliFazlaMesailer(PersonelFazlaMesai pfm) {
		if (pfm != null && pfm.getId() != null) {
			if (this.hataliFazlaMesailer == null)
				this.hataliFazlaMesailer = new ArrayList<PersonelFazlaMesai>();
			boolean ekle = true;
			for (PersonelFazlaMesai personelFazlaMesai : hataliFazlaMesailer) {
				if (personelFazlaMesai.getId().equals(pfm.getId()))
					ekle = false;
			}
			if (ekle)
				this.hataliFazlaMesailer.add(pfm);
		}
	}

	public void setHataliFazlaMesailer(List<PersonelFazlaMesai> hataliFazlaMesailer) {
		this.hataliFazlaMesailer = hataliFazlaMesailer;
	}

	@Transient
	public double ucretiOdenenMesaiHesapla() {
		double saat = 0d;
		boolean icap = false;
		try {
			icap = this.getVardiya() != null && this.getVardiya().isIcapVardiyasi();
		} catch (Exception e) {
			logger.debug("");
		}

		double icapciSaat = 0.0d;
		if (icap) {

			if (this.getHareketDurum() && (this.getIcapciMesaiSaat() == null || this.getIcapciMesaiSaat() <= 0.0d)) {
				double fazlaCalisma = 0;
				if (this.getFazlaMesailer() != null) {
					for (PersonelFazlaMesai pfm : this.getFazlaMesailer()) {
						if (pfm != null && pfm.getDurum() && pfm.isOnaylandi())
							fazlaCalisma += pfm.getFazlaMesaiSaati();
					}
				}
				double icapMolaSaat = this.getIcapSaat();

				if (this.getVardiya().isCalisma())
					icapMolaSaat -= this.getVardiya().getToplamCalismaSuresi();
				icapMolaSaat -= fazlaCalisma;
				double katSayi = this.getIcapKatSayi();
				if (icapMolaSaat > 0 && katSayi > 0) {
					this.setIcapciMesaiSaat(PdksUtil.setSureDoubleTypeRounded(icapMolaSaat * katSayi, this.getFazlaMesaiYuvarla()));

				}

			}
		} else if (this.getFazlaMesailer() != null) {
			try {
				for (PersonelFazlaMesai pfm : this.getFazlaMesailer()) {
					if (pfm != null && pfm.getDurum() && pfm.isOnaylandi() && pfm.isBayram() == false) {
						String kodu = pfm.getFazlaMesaiOnayDurum() != null ? pfm.getFazlaMesaiOnayDurum().getErpKodu() : null;
						if (icap || (kodu != null && kodu.toUpperCase().contains("UCM"))) {
							if (icap || (kodu != null && kodu.toUpperCase().contains("I"))) {
								icapciSaat += pfm.getFazlaMesaiSaati();
							} else
								saat += pfm.getFazlaMesaiSaati();
						}
					}

				}
			} catch (Exception e) {
			}
			this.setIcapciMesaiSaat(icapciSaat);
		}

		this.setUcretiOdenenFazlaMesaiSaat(saat);
		return saat;
	}

	@Transient
	public Double getIcapciMesaiSaat() {
		if (icapciMesaiSaat == null)
			icapciMesaiSaat = 0.0d;
		return icapciMesaiSaat;
	}

	public void setIcapciMesaiSaat(Double value) {
		if (value != null && value.doubleValue() > 0.0d) {
			if (this.getVardiyaDateStr().endsWith("1002") || this.getVardiyaDateStr().endsWith("1010") || this.getVardiyaDateStr().endsWith("1018") || this.getVardiyaDateStr().endsWith("1026"))
				logger.debug(this.getVardiyaDateStr() + " " + value + " - " + this.getCalismaSuresi());
		}
		this.icapciMesaiSaat = value;
	}

	@Transient
	public boolean isVardiyaOnay() {
		return vardiyaOnayli == null || vardiyaOnayli.booleanValue();
	}

	@Transient
	public Double getArgeNormalSuresi() {
		double sure = this.getCalismaSuresi() - this.getDgsSuresi();
		return sure;
	}

	@Transient
	public Double getDgsSuresi() {
		return dgsSuresi;
	}

	public void setDgsSuresi(Double value) {
		if (value != 0.0d) {
			if (this.getVardiyaDateStr().endsWith("1205"))
				logger.debug(value);
		}
		this.dgsSuresi = value;
	}

	@Transient
	public Boolean getAyinIlkGunu() {
		if (vardiyaDateStr != null && ayinIlkGunu == null)
			ayinIlkGunu = vardiyaDateStr.endsWith("01");

		return ayinIlkGunu;
	}

	public void setAyinIlkGunu(Boolean ayinIlkGunu) {
		this.ayinIlkGunu = ayinIlkGunu;
	}

	@Transient
	public ArrayList<HareketKGS> getArgeHareketler() {
		return argeHareketler;
	}

	public void setArgeHareketler(ArrayList<HareketKGS> argeHareketler) {
		this.argeHareketler = argeHareketler;
	}

	@Transient
	public ArrayList<HareketKGS> getArgeGirisHareketleri() {
		return argeGirisHareketleri;
	}

	public void setArgeGirisHareketleri(ArrayList<HareketKGS> argeGirisHareketleri) {
		this.argeGirisHareketleri = argeGirisHareketleri;
	}

	@Transient
	public ArrayList<HareketKGS> getArgeCikisHareketleri() {
		return argeCikisHareketleri;
	}

	public void setArgeCikisHareketleri(ArrayList<HareketKGS> argeCikisHareketleri) {
		this.argeCikisHareketleri = argeCikisHareketleri;
	}

	@Transient
	public Boolean getArgeGun() {
		return argeGun;
	}

	public void setArgeGun(Boolean argeGun) {
		this.argeGun = argeGun;
	}

	public void entityRefresh() {

	}

	@Transient
	public String getTableName() {
		return TABLE_NAME;
	}

}
