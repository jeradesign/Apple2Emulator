/*	Main emulator class */

package com.jera.apple2;

import java.io.*;

public class Emulator
{
	public static boolean DEBUG = false;
	
    public static void main(String args[])
    	throws IOException, EmulatorException
    {
    	RAM myRAM = new RAM();
    	int addr = 0;
if (true) {
    	addr = myRAM.bload("apple2rom.bin");
    	myRAM.poke(0x3f3, 0);
    	myRAM.poke(0x3f4, 0);
    	myRAM.poke(0xe000, 0x4c);
    	myRAM.poke(0xe001, 0x69);
    	myRAM.poke(0xe002, 0xff);
    	myRAM.poke(0x45, 00);
    	myRAM.poke(0x46, 00);
    	myRAM.poke(0x47, 00);
    	myRAM.poke(0x4e, 00);
    	myRAM.poke(0x4f, 00);
    	myRAM.poke(0xfca8, 0x60);
    	for (int i=0xf6; i<0x100; i++)
    		myRAM.poke(i, 0);
    	for (int i=0x400; i<0x800; i++)
    		myRAM.poke(i, ' ' + 0x80);
		for (int i=0x800; i<0xC000; i++) {
			myRAM.poke(i, 0);
		}
}
    	if (args.length >= 1)
    		addr = myRAM.bload(args[0]);
  		
    	RegSet myRegs = new RegSet();
//    	CPU myCPU = new CPU(myRAM, addr);
//    	myCPU.run();

		myRegs.pcReg.setValue(addr);
		Instruction myInstr = new Instruction();
		
		Monitor myMonitor = new Monitor(myRAM, myRegs);

		if (args.length >= 2)
		{
			myMonitor.command(args[1]);
		}
		else // (!DEBUG)
		{
			myMonitor.command(null);
		}
    }
}