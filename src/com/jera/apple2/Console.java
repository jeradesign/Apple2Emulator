package com.jera.apple2;

import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class Console extends Canvas implements Pokeable, Peekable
{
	public static int NUM_ROWS = 24;
	public static int NUM_COLS = 40;

	private static final int hgrLineStart[] = {
		0x2000, 0x2080, 0x2100, 0x2180, 0x2200, 0x2280, 0x2300, 0x2380,
		0x2028, 0x20a8, 0x2128, 0x21a8, 0x2228, 0x22a8, 0x2328, 0x23a8,
		0x2050, 0x20d0, 0x2150, 0x21d0, 0x2250, 0x22d0, 0x2350, 0x23d0 };

	public static int [] oldRowBase =
		{	0x0400, 0x0480, 0x0500, 0x0580, 0x0600, 0x0680, 0x0700, 0x0780,
			0x0428, 0x04a8, 0x0528, 0x05a8, 0x0628, 0x06a8, 0x0728, 0x07a8,
			0x0450, 0x04d0, 0x0550, 0x05d0, 0x0650, 0x06d0, 0x0750, 0x07d0	};

	public static int [] rowBase =
		{	0x0000, 0x0080, 0x0100, 0x0180, 0x0200, 0x0280, 0x0300, 0x0380,
			0x0028, 0x00a8, 0x0128, 0x01a8, 0x0228, 0x02a8, 0x0328, 0x03a8,
			0x0050, 0x00d0, 0x0150, 0x01d0, 0x0250, 0x02d0, 0x0350, 0x03d0	};

	public static char[] charArray =
		{
			//	Inverse
			'@', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O',
			'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', '[', '\\', ']', '^', '_',
			' ', '!', '"', '#', '$', '%', '&', '\'','(', ')', '*', '+', ',', '-', '.', '/',
			'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', ':', ';', '<', '=', '>', '?',

			//	Flashing
			'@', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O',
			'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', '[', '\\', ']', '^', '_',
			' ', '!', '"', '#', '$', '%', '&', '\'','(', ')', '*', '+', ',', '-', '.', '/',
			'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', ':', ';', '<', '=', '>', '?',
			
			//	Control
			'@', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O',
			'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', '[', '\\', ']', '^', '_',

			//	Normal
			' ', '!', '"', '#', '$', '%', '&', '\'','(', ')', '*', '+', ',', '-', '.', '/',
			'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', ':', ';', '<', '=', '>', '?',
			'@', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O',
			'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', '[', '\\', ']', '^', '_',

			//	Lowercase
			' ', '!', '"', '#', '$', '%', '&', '\'','(', ')', '*', '+', ',', '-', '.', '/',
			'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', ':', ';', '<', '=', '>', '?'
		};

	int text1Start	= 0x0400;
	int text1End	= 0x07ff;

	int text2Start	= 0x0800;
	int text2End	= 0x0bff;

	int hgr1Start	= 0x2000;
	int hgr1End		= 0x3fff;
	
	int hgr2Start	= 0x4000;
	int hgr2End		= 0x5fff;
	
	private boolean graphicsFlag = false;
	private boolean mixFlag = false;
	private boolean page2Flag = false;
	private boolean hiresFlag = false;

	private int pdl0 = 0;
	private int btn0 = 0;

	private int charWidth = 7;
	private int charHeight = 8;
	char [][] screenBuf = new char[NUM_ROWS][NUM_COLS];
	
	public Image text1Image;
	public Image text2Image;
	public Image hgr1Image;
	public Image hgr2Image;
	
	private Image displayImage;

	private Vector keyQueue = new Vector();
	
	static Font ttyFont = new Font("Courier", Font.PLAIN, 9);
;

	public void addNotify()
	{
		super.addNotify();
		
		text1Image = createImage(280,192);
		text2Image = createImage(280,192);
		hgr1Image = createImage(280,192);
		hgr2Image = createImage(280,192);
		
		displayImage = text1Image;
	}

	public void poke(int addr, int value) throws BadAddressException
	{
		if (!((addr >= text1Start && addr <= text1End) ||
			(addr >= text2Start && addr <= text2End) ||
			(addr >= hgr1Start && addr <= hgr1End) ||
			(addr >= hgr2Start && addr <= hgr2End) ||
		    (addr >= 0xc000 && addr <= 0xcfff)))
			throw new BadAddressException("Bad screen address: 0x" + Integer.toHexString(addr));

		if (false) {
		char c = (char) (value & 0x7f);
		if (c == 0x0d)
			c = '\n';
		System.out.print(""+c);
		System.out.flush();
		}

		if (addr >= 0xc000 && addr <= 0xcfff) {
			peek(addr);
			return;
		}

		Image targetImage = null;
		if (addr >= text1Start && addr <= text1End) {
			targetImage = text1Image;
		}
		else if (addr >= text2Start && addr <= text2End) {
			targetImage = text2Image;
		}
		else if (addr >= hgr1Start && addr <= hgr1End) {
//			System.out.println("targetImage = hgr1Image");
			targetImage = hgr1Image;
//			System.out.println("hgr1Image = " + hgr1Image);
		}
		else if (addr >= hgr2Start && addr <= hgr2End) {
			targetImage = hgr2Image;
		}

		if (targetImage == null) {
			new Error().printStackTrace();
		}

		int maskAddr = addr & 0x03ff;	// Mask off low 1k

		for (int i = 0; i < NUM_ROWS; i++) {
			if (maskAddr >= rowBase[i] && maskAddr < rowBase[i] + NUM_COLS) {
				int j = maskAddr - rowBase[i];
				if (targetImage == text1Image || targetImage == text2Image) {
//					System.out.println("Addr = " + addr + ", i = " + i + ", j = " + j + ", value = " + value + ", charArray[value] = " + charArray[value]);
					Graphics g = targetImage.getGraphics();
					g.setColor(getBackground());
					g.fillRect(j*charWidth, i*charHeight, charWidth, charHeight);
					g.setColor(getForeground());
					g.setFont(ttyFont);
					g.drawChars(charArray, value, 1, j * charWidth, (i + 1) * charHeight);
					g.dispose();
				}
				else if (targetImage == hgr1Image || targetImage == hgr2Image) {
					Graphics g = targetImage.getGraphics();
					int y = 8 * i + (addr >> 10);
//					System.out.println("y = " + y);
					for (int x = 0; x < 7; x++) {
						if (((1 << x) & value) != 0) {
							g.setColor(Color.white);
						}
						else {
							g.setColor(Color.black);
						}
						g.drawLine(j * 7 + x, y, j * 7 + x + 1, y);
					}
					g.dispose();
				}
				else {
					new Error().printStackTrace();
				}
				if (targetImage == displayImage) {
					repaint(16L);	// approximately 1/60 second
				}
				break;
			}
		}
	}

	public int peek(int addr) throws BadAddressException
	{
		if (addr >= 0xc000 && addr <= 0xc00f) {
			try {
				int retval = ((Integer) (keyQueue.firstElement())).intValue();
				if (retval == 0x0a)
					retval = 0x0d;
				return retval | 0x80;
			}
			catch (NoSuchElementException e) {
				return 0x00;
			}
		}
		else if (addr >= 0xc010 && addr <= 0xc01f) {
			try {
				keyQueue.removeElementAt(0);
			}
			catch (ArrayIndexOutOfBoundsException e) {
			} // not a problem
			return 0x00;
		}
		else if (addr == 0xc050) {
			if (graphicsFlag == false) {
				graphicsFlag = true;
				adjustDisplayImage();
				repaint();
			}
			return 0x00;
		}
		else if (addr == 0xc051) {
			if (graphicsFlag == true) {
				graphicsFlag = false;
				adjustDisplayImage();
				repaint();
			}
			return 0x00;
		}
		else if (addr == 0xc052) {
			if (mixFlag == true) {
				mixFlag = false;
				adjustDisplayImage();
				repaint();
			}
			return 0x00;
		}
		else if (addr == 0xc053) {
			if (mixFlag == false) {
				mixFlag = true;
				adjustDisplayImage();
				repaint();
			}
			return 0x00;
		}
		else if (addr == 0xc054) {
			if (page2Flag == true) {
				page2Flag = false;
				adjustDisplayImage();
				repaint();
			}
			return 0x00;
		}
		else if (addr == 0xc055) {
			if (page2Flag == false) {
				page2Flag = true;
				adjustDisplayImage();
				repaint();
			}
			return 0x00;
		}
		else if (addr == 0xc056) {
			if (hiresFlag == true) {
				hiresFlag = false;
				adjustDisplayImage();
				repaint();
			}
			return 0x00;
		}
		else if (addr == 0xc057) {
			if (hiresFlag == false) {
				hiresFlag = true;
				adjustDisplayImage();
				repaint();
			}
			return 0x00;
		}
		else if (addr >= 0xc064 && addr <= 0xc067) {
			return 0;
		}
		else {
			throw new BadAddressException(addr);
		}
	}
	
	public void adjustDisplayImage()
	{
		if (graphicsFlag == true && hiresFlag == true && page2Flag == false) {
			displayImage = hgr1Image;
		}
		else if (graphicsFlag == true && hiresFlag == true && page2Flag == true) {
			displayImage = hgr2Image;
		}
		else if (page2Flag == false) {
			displayImage = text1Image;
		}
		else /* (page2Flag == true) */ {
			displayImage = text2Image;
		}
	}

	public boolean keyDown(Event e, int key)
	{
		if (!graphicsFlag) {
			keyQueue.addElement(new Integer(Character.toUpperCase((char) key)));
		}
		else {
			if (key == '>') {
				pdl0 = 0xff;
			}
			else if (key == '<') {
				pdl0 = 0x00;
			}
			else if (key == ' ') {
				btn0 = 1;
			}
		}
//		System.out.println("Keycode = 0x" + Integer.toHexString(key));
		return true;
	}

	public void paint(Graphics g)
	{
		g.drawImage(displayImage, 0, 0, null);
	}

	public void update(Graphics g) {
		paint(g);
	}
}