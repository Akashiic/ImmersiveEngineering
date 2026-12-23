package blusunrize.lib.manual.links;

import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.SplitResult.Token;
import blusunrize.lib.manual.TextSplitter;
import com.google.common.collect.ImmutableList;

import java.util.ArrayList;
import java.util.List;

/** Finds the links, like {@code <link;entry;text;anchor>}, in a text */
public class EntryWithLinks
{
	private final List<Token> tokens;

	public EntryWithLinks(String entryText, ManualInstance manual)
	{
		ImmutableList.Builder<Token> tokens = ImmutableList.builder();
		for(String token : splitWhitespace(entryText))
			if(token.startsWith("<link")&&token.endsWith(">"))
			{
				String[] segment = token.substring(0, token.length()-1).split(";");
				if(segment.length<3)
					break;
				tokens.add(new Token(segment[2], new Link(segment[2], segment[1], segment.length>3?segment[3]: TextSplitter.START, manual)));
			}
			else
				tokens.add(new Token(token));
		this.tokens = tokens.build();
	}

	/** @return words, spaces and commands, and every link in one piece */
	public List<Token> getUnsplitTokens()
	{
		return tokens;
	}

	public static List<String> splitWhitespace(String in)
	{
		List<String> parts = new ArrayList<String>();
		for(int i = 0; i<in.length(); )
		{
			int start = i;
			char first = in.charAt(i++);
			while(i<in.length())
			{
				Action action = shouldSplit(first, in.charAt(i));
				if(action!=Action.END_BEFORE)
					i++;
				if(action!=Action.ADD)
					break;
			}
			parts.add(in.substring(start, i));
		}
		return parts;
	}

	private enum Action
	{
		ADD,
		END_BEFORE,
		END_AFTER
	}
	private static Action shouldSplit(char start, char here)
	{
		if(start=='<')
			return here=='>'?Action.END_AFTER: Action.ADD;
		if(here=='<'||Character.isWhitespace(start)!=Character.isWhitespace(here))
			return Action.END_BEFORE;
		if(Character.isWhitespace(here))
		{
			if((start=='\n'&&here=='\r')||(start=='\r'&&here=='\n'))
				return Action.END_AFTER;
			if(here=='\r'||here=='\n'||start=='\r'||start=='\n')
				return Action.END_BEFORE;
		}
		return Action.ADD;
	}
}
