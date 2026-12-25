package org.pdks.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.apache.log4j.Logger;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.pdks.session.PdksUtil;

@Entity(name = VardiyaSaat.TABLE_NAME)
public class VardiyaSaat extends BasePDKSObject implements Serializable, Cloneable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8682443348377801487L;

	static Logger logger = Logger.getLogger(VardiyaSaat.class);

	public static final String TABLE_NAME = "VARDIYA_SAAT";
	public static final String COLUMN_NAME_NORMAL_SURE = "NORMAL_SURE";
	public static final String COLUMN_NAME_CALISMA_SURESI = "CALISMA_SURESI";
	public static final String COLUMN_NAME_DGS_SURESI = "DGS_SURESI";
	public static final String COLUMN_NAME_VARDIYA_EK_SAAT = "VARDIYA_EK_SAAT_ID";
	public static final String COLUMN_NAME_GUNCELLEME_TARIHI = "GUNCELLEME_TARIHI";

	private double normalSure = 0d, calismaSuresi = 0d, resmiTatilSure = 0d, aksamVardiyaSaatSayisi = 0d;
	private Double resmiTatilKanunenEklenenSure = 0d, dgsSuresi = 0d, ucretiOdenenFazlaMesaiSaat = 0d, icapciMesaiSaat = 0d;

	private Date guncellemeTarihi;

	private VardiyaEkSaat ekSaat;

	private VardiyaGun vg;

	public VardiyaSaat() {
		super();
		this.setGuncellendi(false);
	}

	@Column(name = COLUMN_NAME_NORMAL_SURE)
	public double getNormalSure() {
		return normalSure;
	}

	public void setNormalSure(double value) {
		if (!guncellendi) {
			String key = vg != null ? vg.getVardiyaKeyStr() : "";
			this.setGuncellendi(PdksUtil.isDoubleDegisti(value, normalSure));
			if (guncellendi && vg != null)
				logger.debug(id + " " + key + " " + normalSure + " - " + vg.getNormalSure());
		}

		this.normalSure = value;
	}

	@Column(name = COLUMN_NAME_CALISMA_SURESI)
	public double getCalismaSuresi() {
		return calismaSuresi;
	}

	public void setCalismaSuresi(double value) {
		String key = vg != null ? vg.getVardiyaKeyStr() : "";
		if (!guncellendi) {
			this.setGuncellendi(PdksUtil.isDoubleDegisti(value, calismaSuresi));
			if (guncellendi && vg != null)
				logger.debug(id + " " + key + " " + calismaSuresi + " - " + vg.getCalismaSuresi());
		}

		this.calismaSuresi = value;
	}

	@Column(name = COLUMN_NAME_DGS_SURESI)
	public Double getDgsSuresi() {
		return dgsSuresi;
	}

	public void setDgsSuresi(Double value) {
		if (!guncellendi) {
			String key = vg != null ? vg.getVardiyaKeyStr() : "";
			if (key.endsWith("1202"))
				logger.debug(value);
			this.setGuncellendi(PdksUtil.isDoubleDegisti(value, dgsSuresi));
			if (guncellendi && vg != null)
				logger.debug(id + " " + key + " " + dgsSuresi + " - " + vg.getDgsSuresi());
		}

		this.dgsSuresi = value;
	}

	@ManyToOne(cascade = CascadeType.REFRESH)
	@JoinColumn(name = COLUMN_NAME_VARDIYA_EK_SAAT)
	@Fetch(FetchMode.JOIN)
	public VardiyaEkSaat getEkSaat() {
		return ekSaat;
	}

	public void setEkSaat(VardiyaEkSaat value) {
		if (value != null && value.getId() != null) {
			if (resmiTatilSure == 0.0d)
				this.setResmiTatilSure(value.getResmiTatilSure());
			if (aksamVardiyaSaatSayisi == 0.0d)
				this.setAksamVardiyaSaatSayisi(value.getAksamVardiyaSaatSayisi());
			if (resmiTatilKanunenEklenenSure == null || resmiTatilKanunenEklenenSure.doubleValue() == 0.0d)
				this.setResmiTatilKanunenEklenenSure(value.getResmiTatilKanunenEklenenSure());
			if (ucretiOdenenFazlaMesaiSaat == null || ucretiOdenenFazlaMesaiSaat.doubleValue() == 0.0d)
				this.setUcretiOdenenFazlaMesaiSaat(value.getUcretiOdenenFazlaMesaiSaat());
			if (icapciMesaiSaat == null || icapciMesaiSaat.doubleValue() == 0.0d)
				this.setIcapciMesaiSaat(value.getIcapciMesaiSaat());
		}
		this.ekSaat = value;
	}

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = COLUMN_NAME_GUNCELLEME_TARIHI)
	public Date getGuncellemeTarihi() {
		return guncellemeTarihi;
	}

	public void setGuncellemeTarihi(Date guncellemeTarihi) {
		this.guncellemeTarihi = guncellemeTarihi;
	}

	@Transient
	public double getResmiTatilSure() {
		return resmiTatilSure;
	}

	public void setResmiTatilSure(double value) {
		if (!guncellendi)
			this.setGuncellendi(PdksUtil.isDoubleDegisti(value, resmiTatilSure));
		this.resmiTatilSure = value;
	}

	@Transient
	// @Column(name = COLUMN_NAME_RT_KANUNI_EKLENEN_SURE, updatable = false, insertable = false)
	public Double getResmiTatilKanunenEklenenSure() {
		return resmiTatilKanunenEklenenSure;
	}

	public void setResmiTatilKanunenEklenenSure(Double value) {
		if (!guncellendi)
			this.setGuncellendi(PdksUtil.isDoubleDegisti(value, resmiTatilKanunenEklenenSure));
		this.resmiTatilKanunenEklenenSure = value;
	}

	@Transient
	// @Column(name = COLUMN_NAME_AKSAM_VARDIYA, updatable = false, insertable = false)
	public double getAksamVardiyaSaatSayisi() {
		return aksamVardiyaSaatSayisi;
	}

	public void setAksamVardiyaSaatSayisi(double value) {
		if (!guncellendi)
			this.setGuncellendi(PdksUtil.isDoubleDegisti(value, aksamVardiyaSaatSayisi));
		this.aksamVardiyaSaatSayisi = value;
	}

	@Transient
	public Double getUcretiOdenenFazlaMesaiSaat() {
		return ucretiOdenenFazlaMesaiSaat;
	}

	public void setUcretiOdenenFazlaMesaiSaat(Double value) {
		if (!guncellendi)
			this.setGuncellendi(PdksUtil.isDoubleDegisti(value, ucretiOdenenFazlaMesaiSaat));
		this.ucretiOdenenFazlaMesaiSaat = value;
	}

	@Transient
	public Double getIcapciMesaiSaat() {
		return icapciMesaiSaat;
	}

	public void setIcapciMesaiSaat(Double value) {
		if (!guncellendi)
			this.setGuncellendi(PdksUtil.isDoubleDegisti(value, icapciMesaiSaat));
		this.icapciMesaiSaat = value;
	}

	@Transient
	public Object clone() {
		try {

			return super.clone();
		} catch (CloneNotSupportedException e) {
			// bu class cloneable oldugu icin buraya girilmemeli...
			throw new InternalError();
		}
	}

	@Transient
	public double getResmiTatilToplamSure() {
		double resmiTatilToplamSure = resmiTatilSure + (resmiTatilKanunenEklenenSure != null ? resmiTatilKanunenEklenenSure.doubleValue() : 0.0d);
		return resmiTatilToplamSure;
	}

	@Transient
	public boolean getEksikCalisma() {
		boolean eksikCalisma = normalSure > 0 && normalSure > calismaSuresi;
		return eksikCalisma;
	}

	@Transient
	public boolean isEkSaatEkle() {
		double ekSaatToplam = resmiTatilSure + aksamVardiyaSaatSayisi + ucretiOdenenFazlaMesaiSaat + (icapciMesaiSaat != null ? icapciMesaiSaat.doubleValue() : 0.0d) + (resmiTatilKanunenEklenenSure != null ? resmiTatilKanunenEklenenSure.doubleValue() : 0.0d);
		boolean ekSaatEkle = ekSaatToplam > 0.0d;
		return ekSaatEkle;
	}

	@Transient
	public VardiyaGun getVg() {
		return vg;
	}

	public void setVg(VardiyaGun vg) {
		this.vg = vg;
	}

	public void entityRefresh() {

	}

	@Transient
	public String getTableName() {
		return TABLE_NAME;
	}
}
