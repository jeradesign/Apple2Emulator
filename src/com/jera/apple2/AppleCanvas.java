package com.jera.apple2;

import java.awt.*;
import java.awt.event.*;

public class Console extends Canvas implements Pokeable, Peekable
{
	public static int NUM_ROWS = 24;
	public static int NUM_COLS = 40;
	
	public static int [] rowBase =
		{	0x0400, 0x0480, 0x0500, 0x0580, 0x0600, 0x0680, 0x0700, 0x0780,
			0x0428, 0x04a8, 0x0528, 0x05a8, 0x0628, 0x06a8, 0x0728, 0x07a8,
			0x0450, 0x04d0, 0x0550, 0x05d0, 0x0650, 0x06d0, 0x0750, 0x07d0	};

	int startAddr = 0x0400;
	int endAddr = 0x07ff;
	
	private int charWidth = 10;
	private int charHeight = 10;
	char [][] screenBuf = new char[NUM_ROWS][NUM_COLS];
	
	private Vector keyQueue = new Vector();

	public AppleCanvas()
	{
		for (int i = 0; i < NUM_ROWS; i++)
		{
			for (int j = 0; j < NUM_COLS; j++)
			{
				screenBuf[i][j] = ' ';
			}
		}
		
		for (int j = 0; j < NUM_COLS; j++)
		{ 
			screenBuf[0][j] = (char) ('0' + j % 10);
		}
		
		for (int i = 0; i < NUM_ROWS; i++)
		{
			screenBuf[i][0] = (char) ('0' + i % 10);
		}
	}
	
	public void poke(int addr, int value) throws BadAddressException
	{
		if (addr < startAddr || addr > endAddr)
			throw new BadAddressException("Bad screen address: 0x" + Integer.toHexString(addr));

		for (int i = 0; i < NUM_ROWS; i++)
		{
			if (addr >= rowBase[i] && addr < rowBase[i] + NUM_COLS)
			{
				screenBuf[i][rowBase[i] - addr] = (char) value;
				break;
			}
		}
	}
	
	public int peek(int addr) throws BadAddressException
	{
		if (addr >= 0xc000 && addr <= 0xc00f)
		{
			try {
				int retval = ((Integer) (keyQueue.firstElement())).intValue();
				return retval | 0x80;
			} catch (NoSuchElementException e)
			{
				return 0x00;
			}
		}
		else if (addr >= 0xc010 && addr <= 0xc01f)
		{
			try {
				keyQueue.reomveElementAt(0);
			} catch (ArrayIndexOutOfBoundsException e)
			{ } // not a problem
			return 0x00;
		}
		else
		{
			throw new BadAddressException(addr);
		}
	}
	
	public keyDown(Event e, int key)
	{
		keyQueue.addElement(new Integer(key));
	}
	
	public void paint(Graphics g)
	{
		for (int i = 0; i < NUM_ROWS; i++)
		{
			for (int j = 0; j < NUM_COLS; j++)
			{
				g.drawChars(screenBuf[i], j, 1, j * charWidth, (i + 1) * charHeight);
			}
		}
	}
}