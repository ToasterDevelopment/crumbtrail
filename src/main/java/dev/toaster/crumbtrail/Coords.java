package dev.toaster.crumbtrail;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Block coords, and the parsing of them from commands and chat. */
public record Coords(int x, int y, int z) {
	/** Coords plus the spot name typed next to them. {@code name} is empty if only coords were typed. */
	public record Named(String name, Coords coords) {}

	/** Coords found at [start, end) in some text. */
	public record Found(int start, int end, Coords coords) {}

	private static final String NUMBER = "(-?(?:0|[1-9]\\d{0,7})(?:\\.\\d{1,20})?)";
	private static final String SEPARATOR = "(?:\\s*,\\s*|\\s+)";
	/** "10 64 -20", "10, 64, -20", "x: 10 y: 64 z: -20", "X=10, Y=64, Z=-20" */
	private static final String XYZ = "(?:x\\s*[:=]?\\s*)?" + NUMBER + SEPARATOR
			+ "(?:y\\s*[:=]?\\s*)?" + NUMBER + SEPARATOR
			+ "(?:z\\s*[:=]?\\s*)?" + NUMBER;

	private static final Pattern ONLY = Pattern.compile(XYZ, Pattern.CASE_INSENSITIVE);
	private static final Pattern NAME_FIRST = Pattern.compile("(?<name>.+?)\\s+" + XYZ, Pattern.CASE_INSENSITIVE);
	private static final Pattern NAME_LAST = Pattern.compile(XYZ + "\\s+(?<name>.+)", Pattern.CASE_INSENSITIVE);
	/** Exactly three numbers in a row: not part of a word, a time, or a longer run of numbers. */
	private static final Pattern IN_CHAT = Pattern.compile(
			"(?<![\\w.,/-])(?<!\\d:)(?<!\\b\\d{1,9}[\\s,]{1,3})" + XYZ + "(?![\\w/:%]|\\.\\d|[\\s,]{1,3}-?\\d)",
			Pattern.CASE_INSENSITIVE);

	/** Parses text that is nothing but coords, or returns null. */
	public static Coords parse(String text) {
		Matcher m = ONLY.matcher(text.trim());
		return m.matches() ? from(m) : null;
	}

	/** Parses "name x y z" or "x y z name". Returns null if there are no coords, i.e. it's all name. */
	public static Named parseNamed(String text) {
		String s = text.trim();
		Matcher m = ONLY.matcher(s);
		if (m.matches()) return new Named("", from(m));
		m = NAME_FIRST.matcher(s);
		if (m.matches()) return new Named(m.group("name"), from(m));
		m = NAME_LAST.matcher(s);
		if (m.matches()) return new Named(m.group("name"), from(m));
		return null;
	}

	/** Finds every set of plausible coords in a chat message. */
	public static List<Found> findAll(String text) {
		List<Found> found = new ArrayList<>();
		Matcher m = IN_CHAT.matcher(text);
		while (m.find()) {
			Coords c = from(m);
			if (c.inWorld()) found.add(new Found(m.start(), m.end(), c));
		}
		return found;
	}

	/** Whether these are inside Minecraft's world border and the tallest possible build range. */
	public boolean inWorld() {
		return Math.abs(x) <= 30_000_000 && Math.abs(z) <= 30_000_000 && y >= -2032 && y <= 2031;
	}

	@Override
	public String toString() {
		return x + " " + y + " " + z;
	}

	private static Coords from(Matcher m) {
		// The name group comes first in NAME_FIRST, which shifts the number groups by one.
		int first = m.pattern() == NAME_FIRST ? 2 : 1;
		return new Coords(block(m.group(first)), block(m.group(first + 1)), block(m.group(first + 2)));
	}

	private static int block(String number) {
		return (int) Math.floor(Double.parseDouble(number));
	}
}
