/**	6502 Emulator */

package	com.jera.apple2;

public class CPU implements	Runnable
{
	Reg8 a;
	Reg8 x;
	Reg8 y;
	Reg8 sp;
	Reg16 pc;
	RegP p;

	RAM	myRAM;

	public CPU(RAM theRAM, int thePC)
	{
		myRAM =	theRAM;
		pc = new Reg16(thePC);

		a =	new	Reg8(0);
		x =	new	Reg8(0);
		y =	new	Reg8(0);
		sp = new Reg8(0xff);
		p =	new	RegP(0);
	}
	
	public void	run()
	{
	}
}