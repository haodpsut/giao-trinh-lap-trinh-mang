package model.Beans;

/**
 * CODE (Code 3.2): mot hang cua bang Students (slide tr.176).
 * Viet theo kieu lop Info cua Code 7.3 (truong rieng, getter/setter) de
 * Chuong 7 dung lai trong mo hinh MVC.
 */
public class Student {
	private int id, math, phys, chem;
	private String name;
	private double aver;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getMath() {
		return math;
	}

	public void setMath(int math) {
		this.math = math;
	}

	public int getPhys() {
		return phys;
	}

	public void setPhys(int phys) {
		this.phys = phys;
	}

	public int getChem() {
		return chem;
	}

	public void setChem(int chem) {
		this.chem = chem;
	}

	public double getAver() {
		return aver;
	}

	public void setAver(double aver) {
		this.aver = aver;
	}

	// slide: avr=(math+phys+chem)/3 la phep chia NGUYEN (25/3 = 8);
	// chia cho 3.0 va lam tron 2 chu so: 25/3.0 = 8.33
	public void tinhAver() {
		this.aver = Math.round((math + phys + chem) * 100 / 3.0) / 100.0;
	}
}
