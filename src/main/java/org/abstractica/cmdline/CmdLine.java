package org.abstractica.cmdline;

import org.abstractica.base.io.textio.TextInput;
import org.abstractica.base.io.textio.TextOutput;
import org.abstractica.base.io.textio.terminal.TerminalOutput;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class CmdLine
{
	/**
	 * Runs a command line through the system shell ({@code sh -c} on Linux and
	 * macOS, {@code cmd.exe /c} on Windows), so quotes, spaces and redirections
	 * in {@code cmd} mean what they mean in that shell. The process's standard
	 * output and standard error are merged and passed line by line to
	 * {@code processOut}.
	 *
	 * @return the process's exit code
	 */
	public static int runCommand(String cmd, TextOutput processOut)
	{
		try
		{
			processOut.println("Running cmd: " + cmd);
			Process process = new ProcessBuilder(shellCommand(cmd, isWindows()))
					.redirectErrorStream(true)
					.start();
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream())))
			{
				reader.lines().forEach(processOut::println);
			}
			int exitCode = process.waitFor();
			processOut.println("Command exit code: " + exitCode);
			return exitCode;
		}catch(Exception e)
		{
			throw new RuntimeException("Could not run command: " + cmd, e);
		}
	}

	/**
	 * The argument list that runs {@code cmd} through the system shell.
	 * <p>
	 * On Linux and macOS the whole command line is one argument to
	 * {@code sh -c}; splitting it on spaces (as {@code Runtime.exec(String)}
	 * does) would hand {@code sh} only the first word.
	 * <p>
	 * On Windows the list is split on whitespace exactly as
	 * {@code Runtime.exec(String)} split it before, because Windows joins the
	 * arguments back into one command line that {@code cmd.exe} parses itself;
	 * this keeps the Windows behaviour unchanged.
	 */
	static List<String> shellCommand(String cmd, boolean windows)
	{
		if(windows)
		{
			List<String> args = new ArrayList<>();
			StringTokenizer st = new StringTokenizer("cmd.exe /c " + cmd);
			while(st.hasMoreTokens())
			{
				args.add(st.nextToken());
			}
			return args;
		}
		return List.of("sh", "-c", cmd);
	}

	private static boolean isWindows()
	{
		return System.getProperty("os.name").toLowerCase().startsWith("windows");
	}

	public static int runCommand(String cmd)
	{
		return runCommand(cmd, new TerminalOutput());
	}
}
