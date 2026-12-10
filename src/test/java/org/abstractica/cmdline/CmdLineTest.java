package org.abstractica.cmdline;

import org.abstractica.base.io.textio.TextOutput;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CmdLineTest
{
	/** Collects everything written to it. */
	static final class Captured implements TextOutput
	{
		final StringBuilder text = new StringBuilder();

		/** What the process printed: everything except CmdLine's own "Running cmd:" line. */
		String processOutput()
		{
			return text.toString().lines()
					.filter(l -> !l.startsWith("Running cmd: "))
					.reduce("", (a, b) -> a + b + "\n");
		}

		@Override
		public void putNext(String item)
		{
			text.append(item);
		}
	}

	@Test
	void unixCommandLineIsOneArgumentToSh()
	{
		assertEquals(List.of("sh", "-c", "openscad -o \"a b.stl\" \"a b.scad\""),
				CmdLine.shellCommand("openscad -o \"a b.stl\" \"a b.scad\"", false));
	}

	@Test
	void windowsCommandLineIsSplitAsBefore()
	{
		assertEquals(List.of("cmd.exe", "/c", "openscad", "-o", "\"x.stl\"", "\"x.scad\""),
				CmdLine.shellCommand("openscad -o \"x.stl\" \"x.scad\"", true));
	}

	@Test
	@DisabledOnOs(OS.WINDOWS)
	void allArgumentsReachTheCommand()
	{
		Captured out = new Captured();
		int exit = CmdLine.runCommand("echo hello brave world", out);
		assertEquals(0, exit);
		assertTrue(out.processOutput().contains("hello brave world"), out.text.toString());
	}

	@Test
	@DisabledOnOs(OS.WINDOWS)
	void quotedArgumentWithSpacesStaysOneArgument()
	{
		Captured out = new Captured();
		CmdLine.runCommand("printf '[%s]\\n' \"a b\" c", out);
		assertTrue(out.processOutput().contains("[a b]"), out.text.toString());
		assertTrue(out.processOutput().contains("[c]"), out.text.toString());
	}

	@Test
	@DisabledOnOs(OS.WINDOWS)
	void exitCodeIsReturned()
	{
		assertEquals(3, CmdLine.runCommand("exit 3", new Captured()));
	}

	@Test
	@DisabledOnOs(OS.WINDOWS)
	void standardErrorIsPassedOn()
	{
		Captured out = new Captured();
		CmdLine.runCommand("echo to-stderr 1>&2", out);
		assertTrue(out.processOutput().contains("to-stderr"), out.text.toString());
	}

	@Test
	@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
	@DisabledOnOs(OS.WINDOWS)
	void muchStandardErrorDoesNotHang()
	{
		// 2 MB on stderr: more than any pipe buffer; hangs if stderr is not drained
		assertEquals(0, CmdLine.runCommand("head -c 2000000 /dev/zero | tr '\\\\0' x 1>&2", new Captured()));
	}
}
