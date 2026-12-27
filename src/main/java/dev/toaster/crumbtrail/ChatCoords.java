package dev.toaster.crumbtrail;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Adds clickable [save | go] buttons after coords in a chat message. */
public final class ChatCoords {
	private record Run(String text, Style style) {}

	/** Returns the message with buttons after its coords, or the same message if it has none. */
	public static Component link(Component message) {
		List<Coords.Found> found = Coords.findAll(message.getString());
		if (found.isEmpty()) return message;

		// Coords can span several styled pieces, so work on the flattened message.
		List<Run> runs = new ArrayList<>();
		message.visit((style, text) -> {
			runs.add(new Run(text, style));
			return Optional.empty();
		}, Style.EMPTY);

		MutableComponent out = Component.empty();
		int pos = 0;
		boolean linked = false;
		for (Coords.Found f : found) {
			// Leave coords alone if the server already made them clickable (e.g. /locate).
			if (hasClick(runs, f.start(), f.end())) continue;
			append(out, runs, pos, f.end());
			out.append(Component.literal(" [").withStyle(ChatFormatting.GRAY))
					.append(save("save", f.coords()))
					.append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
					.append(go("go", f.coords()))
					.append(Component.literal("]").withStyle(ChatFormatting.GRAY));
			pos = f.end();
			linked = true;
		}
		if (!linked) return message;
		append(out, runs, pos, Integer.MAX_VALUE);
		return out;
	}

	/** Fills in the save command so only the name is left to type. */
	static Component save(String text, Coords coords) {
		return Component.literal(text).withStyle(style -> style
				.withColor(ChatFormatting.AQUA)
				.withClickEvent(new ClickEvent.SuggestCommand("/crumb save " + coords + " "))
				.withHoverEvent(new HoverEvent.ShowText(Component.literal("Save this spot: just type a name"))));
	}

	/** Shows the arrow to the coords without saving them. */
	private static Component go(String text, Coords coords) {
		return Component.literal(text).withStyle(style -> style
				.withColor(ChatFormatting.YELLOW)
				.withClickEvent(new ClickEvent.RunCommand("/crumb go " + coords))
				.withHoverEvent(new HoverEvent.ShowText(Component.literal("Show the way to " + coords))));
	}

	private static boolean hasClick(List<Run> runs, int start, int end) {
		int at = 0;
		for (Run run : runs) {
			int runEnd = at + run.text().length();
			if (at < end && runEnd > start && run.style().getClickEvent() != null) return true;
			at = runEnd;
		}
		return false;
	}

	/** Copies the [start, end) part of the message to {@code out}, keeping its styling. */
	private static void append(MutableComponent out, List<Run> runs, int start, int end) {
		int at = 0;
		for (Run run : runs) {
			int from = Math.max(start, at);
			int to = Math.min(end, at + run.text().length());
			if (from < to) out.append(Component.literal(run.text().substring(from - at, to - at)).setStyle(run.style()));
			at += run.text().length();
		}
	}

	private ChatCoords() {}
}
