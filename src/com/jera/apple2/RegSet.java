package	com.jera.apple2;

public class RegSet implements Cloneable
{
	public Reg8 aReg;
	public Reg8 xReg;
	public Reg8 yReg;
	public Reg8 sReg;
	public RegP pReg;
	public Reg16 pcReg;
	
	public RegSet()
	{
		aReg = new Reg8(0);
		xReg = new Reg8(0);
		yReg = new Reg8(0);
		sReg = new Reg8(0xff);
		pReg = new RegP(0);
		pcReg = new Reg16(0);
	}
	
	public void print()
	{
		System.out.print(" A=");
		aReg.print();
		System.out.print(" X=");
		xReg.print();
		System.out.print(" Y=");
		yReg.print();
		System.out.print(" P=");
		pReg.print();
		System.out.print(" S=");
		sReg.print();
    }
    
    public Object clone()
    {
    	RegSet newRS = new RegSet();
    	newRS.aReg = (Reg8) aReg.clone();
    	newRS.xReg = (Reg8) xReg.clone();
    	newRS.yReg = (Reg8) yReg.clone();
    	newRS.pReg = (RegP) pReg.clone();
    	newRS.sReg = (Reg8) sReg.clone();
    	newRS.pcReg = (Reg16) pcReg.clone();
    	return newRS;
    }
}
