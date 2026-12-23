package blusunrize.lib.manual;

import blusunrize.lib.manual.links.Link;
import com.google.common.collect.ImmutableList;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** The text of an entry, cut to pages, lines and words */
public class SplitResult
{
	public final List<List<List<Token>>> entry;
	public final Map<String, Integer> pageByAnchor;
	public final Map<Integer, SpecialManualElement> specialByPage;

	SplitResult(List<List<List<Token>>> entry, Map<String, Integer> pageByAnchor, Map<Integer, SpecialManualElement> specialByPage)
	{
		ImmutableList.Builder<List<List<Token>>> pages = ImmutableList.builder();
		for(List<List<Token>> page : entry)
			pages.add(ImmutableList.copyOf(page));
		this.entry = pages.build();
		this.pageByAnchor = Collections.unmodifiableMap(pageByAnchor);
		this.specialByPage = Collections.unmodifiableMap(specialByPage);
	}

	/** A word, or the space between two, that may be part of a link */
	public static class Token
	{
		private final String text;
		private final Link link;

		public Token(String text, Link link)
		{
			this.text = text;
			this.link = link;
		}
		public Token(String text)
		{
			this(text, null);
		}

		public String getText()
		{
			return text;
		}
		/** @return null outside of links */
		public Link getLink()
		{
			return link;
		}

		public boolean isWhitespace()
		{
			return Character.isWhitespace(text.charAt(0));
		}

		public Token copyWithText(String text)
		{
			return new Token(text, link);
		}

		@Override
		public String toString()
		{
			return (link==null?"Text: ": "Link part: ")+text;
		}
	}
}
