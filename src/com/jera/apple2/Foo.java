import java.io.*;

class Foo
{
	public static void main(String args[]) throws IOException
	{
		byte[] bytes = new byte[0x0800];
		DataInputStream dis = new DataInputStream(new FileInputStream(args[0]));
		dis.skipBytes(0x4800);
		dis.readFully(bytes);

		DataOutputStream dos = new DataOutputStream(new FileOutputStream(args[1]));
		dos.write(0x00);
		dos.write(0xf8);
		dos.write(0x00);
		dos.write(0x08);
		dos.write(bytes, 0, 0x0800);
	}
}