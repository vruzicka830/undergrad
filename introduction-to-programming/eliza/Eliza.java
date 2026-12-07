///////////////////////////////////////////////////////////////////////////////
//
// Title:     Eliza
// Files:     Eliza.java, ElizaTests.java, Config.java
// Course:    CS302 (Introduction to Programming), Spring 2016,
//            University of Wisconsin-Madison
//
// Authors:   Vincent Ruzicka and Croix Kimmel (pair programming)
// Note:      Config.java was provided by the course staff.
//
///////////////////////////////////////////////////////////////////////////////

import java.util.Arrays;

import java.util.Scanner;

/**
 * A text-based version of ELIZA, the conversation program Joseph Weizenbaum
 * wrote in 1966. It reads what the user types, looks for keywords and
 * sentence patterns listed in Config, and answers with a matching response,
 * reflecting the user's own words back ("I am" becomes "you are").
 *
 * @author Vincent Ruzicka
 * @author Croix Kimmel
 */
public class Eliza {
	
	/**
	 * This method randomly picks one of the strings from the list. If list 
	 * is null or has 0 elements then null is returned.
	 * 
	 * @param list An array of strings to choose from.
	 * @return One of the strings from the list.
	 */		
	public static String chooseString( String [] list) {
		if (list == null || list.length == 0)
		{
			return null;
		}
		int index = Config.RNG.nextInt(list.length);
		return list[index];
	}
	
	/**
	 * If the word is found in the wordList then the index of the word
	 * is returned, otherwise -1 is returned. If there are multiple matches
	 * the index of the first matching word is returned. If either word or 
	 * wordList is null then -1 is returned.
	 * 
	 * @param word  A word to search for in the list.
	 * @param wordList  The list of Strings in which to search.
	 * @return The index of list where word is found, or -1 if not found.
	 */
	public static int inList( String word, String []wordList) {
		int index = -1;
		if (wordList == null || word == null)
			index = -1;
		else if (wordList != null && word != null){
		index = -1;
		for(int i = wordList.length; i > 0; i--)
		{
			// Fixed in 2026: was wordList[i-1] == word, which only matches when
			// both are the same String object
			if(wordList[i-1].equals(word)){
				index = i-1;
			}
		}
		}
		return index;
	}

	
		
	
	/**
	 * Combines the Strings in list together with a space between each
	 * and returns the resulting string. If list is null then null is
	 * returned.
	 * 
	 * @param list An array of words to be combined.
	 * @return A string containing all the words with a space between each.
	 */
	public static String assemblePhrase( String[] list) {
		String phrase = "";
		if (list == null)
			phrase = null;
		else if (list != null){
		for (int i=0; i<list.length; i++){
				phrase += list[i] + " ";
		}
		phrase = phrase.trim();
		}
		return phrase; //replace with appropriate return value
		}
		//what we want: String s = list[1] + " " + list[2] + " " ...
		//return s
		//Study Strings!
	
	/**
	 * Returns the longest sentence, based on the String length, from 
	 * the array of sentences. Removes spaces from the beginning and
	 * end of each sentence before comparing lengths. If sentences is null
	 * or has a length of 0 then null is returned.
	 * 
	 * Note: String trim method may be useful.
	 * 
	 * @param sentences The array of sentences passed in.
	 * @return The longest sentence without spaces at the beginning or end.
	 */
	public static String findLongest( String [] sentences) {
		String longestSentence = "";
		String trimmedString; 

		if(sentences == null || sentences.length == 0 )
		{
			longestSentence = null; 
		}
		if( sentences != null && sentences.length != 0){
		for(int i = 0; i < sentences.length; i++)
		{
			trimmedString = sentences[i].trim(); 
			if(longestSentence.length() < trimmedString.length() )
			{
				longestSentence = trimmedString; 
			}
		}
		}
		return longestSentence;
	}
	
	/**
	 * Counts the number of times the substring is in the str. Does not 
	 * count overlapping substrings separately. If either parameter 
	 * substring or str is null then -1 is returned.
	 * 
	 * Note: String methods indexOf may be useful for finding whether
	 *       substring occurs within str. One of the indexOf methods
	 *       has a parameter that says where to start looking in the str.
	 *       This might be useful to find the substring again in str, 
	 *       once you have found a substring once.
	 * 
	 * @param str The string to be searched.
	 * @param substring The string to be searched for within str.
	 * @return The number of times substring is found within str or -1 if
	 *         either parameter is null parameter.
	 */
	
	public static int howMany( String substring, String str) {
		int index = 0; 
		int count = 0; 
		if(substring == null || str == null)
		{
			count = -1; 
		}
		if (substring == "" && substring != null && str != null)
			count = str.length();
		
		if(substring != null && str != null && substring != ""){
			
		while(index != -1)
		{
			index = str.indexOf(substring, index); 
			
			if(index != -1)
			{
				index += substring.length(); 
				count++; 
			}
		}
		}
		return count;
	}

	/**
	 * This method performs the following processing to the userInput.
	 * - substitute spaces for all characters but (alphabetic characters, 
	 *   numbers, and ' , ! ? .).
	 * - Change (,!?.) to (!). Parenthesis not included.
	 * 
	 * @param userInput The characters that the user typed in.
	 * @return The character array containing the valid characters.
	 */	
	public static char [] filterChars( String userInput) {
		if (userInput == null)
			return null;
		else{
		char userInputArray[] = new char[userInput.length()]; 

		for (int i = 0; i < userInput.length(); i ++)
		{
			userInputArray[i] = userInput.charAt(i);
		}

		for(int i = 0; i < userInput.length(); i ++)
		{
			if( Character.isLetter(userInputArray[i]) || Character.isDigit(userInputArray[i]) || userInputArray[i] == '\'')
			{
				//do nothing
			}

			else if(userInputArray[i] == ',' || userInputArray[i] == '!' || userInputArray[i] == '?' || userInputArray[i] == '.')
			{
				userInputArray[i] = '!'; 
			}

			else
			{
				userInputArray[i] = ' '; 
			}
		}

		return userInputArray; 
	}}

	/**
	 * Reduces all sequences of 2 or more spaces to 1 space within the 
	 * characters array. If any spaces are removed then the same number
	 * of Null character '\u0000' will fill the elements at the end of the
	 * array.
	 * 
	 * @param characters The series of characters that may have more than one
	 *     space in a row when calling. On return the array of characters will
	 *     not have more than one space in a row and there may be '\u0000'
	 *     characters at the end of the array.
	 */
	public static void removeDuplicateSpaces( char [] characters) {
		// Fixed in 2026: original version skipped ahead after removing a
		// space, so runs of three or more spaces were only partly reduced; also
		// it left one extra character at the end instead of '\u0000'.
		int extraSpaces = 0; //number of extra spaces
		int i = 0;
		while (i < characters.length - 1 - extraSpaces)
		{
			if(characters[i] == ' ' && characters[i+1] == ' ') //checks for consecutive spaces
			{
				extraSpaces++; 	// increment the extra spaces count (used later)

				for(int j = i + 1; j < characters.length - 1; j++)	// moves all character in string up one
				{
					characters[j] = characters[j+1];
				}
			}
			else
			{
				i++; // only move on once this position has no space after it
			}
		}

		int startSpaces = characters.length - extraSpaces;		// value for when to start spaces
		for(int k = startSpaces; k < characters.length; k++)
		{
			characters[k] = '\u0000';
		}

	}
	
	/**
	 * Looks for each word in words within the wordList. 
	 * If any of the words are found then true is returned, otherwise false.
	 * 
	 * @param words List of words to look for.
	 * @param wordList List of words to look through.
	 * @return Whether one of the words was found in wordList.
	 */
	public static boolean findAnyWords(String[] words, String []wordList ) {
		boolean found = false;
		if(words == null)
		{
			return false;
		}
		int index[] = new int[words.length]; 		// creates array with
		{for(int i = 0; i < words.length; i++)
		{
			index[i] = inList(words[i], wordList); 
		}
		
		for(int i = 0; i < words.length; i++)
		{
			if(index[i] != -1)
			{
				found = true; 
			}
		}
		}
		
		return found; 
		
	}	
	
	/**
	 * This method performs the following processing to the userInput and 
	 * returns the longest resulting sentence.
	 * 1) Converts all characters to lower case  
	 * 		See String toLowerCase() method.
	 * 2) Removes any extra spaces at the beginning or end of the input
	 * 		See String trim() method.
	 * 3) Substitute spaces for all characters but alphabetic characters, 
	 *    numbers, and ',.!? and then substitute ! for ,.?
	 *      See filterChars method.
	 * 4) Reduce all sequences of 2 or more spaces to be one space.
	 *      See removeDuplicateSpaces method.
	 * 5) Divide input into separate sentences based on !
	 *      Construct a String from a character array with 
	 *      	String str = new String( arrayName);
	 *      See String split method.
	 *      Example: String[] sentences = str.split("!");
	 * 6) Determine which sentence is longest in terms of characters and
	 *    return it. 
	 *      See findLongest method.
	 * 
	 * @param userInput The characters that the user typed in.
	 * @return The longest sentence from the input.
	 */
	
	public static String initialProcessing( String userInput) {
		userInput = userInput.toLowerCase(); 		// task #1 
		
		userInput = userInput.trim(); 				// task #2 
		
		char filteredStringArray[] = filterChars(userInput); 		// task #3 
		
		removeDuplicateSpaces(filteredStringArray);			// task #4 
		
		String filteredString = new String (filteredStringArray);
		
		String[] sentences = filteredString.split("!");		// task #5 
		
		String processedString = findLongest(sentences); 	// task #6 
		
		return processedString;

	}
	
	// The remaining methods were finished in 2026.
	
	/**
	 * This method creates a new words list replacing any words it finds in
	 * the beforeList with words in the afterList. An array of the resulting
	 * words is returned.  
	 * 
	 * @param words List of words to look through.
	 * @param beforeList List of words to look for.
	 * @param afterList List of words to replace, if the corresponding word in the 
	 * 				before list is found in the words array.
	 * @return The new list of words with replacements.
	 */
	public static String[] replacePairs(String []words, String [] beforeList, String [] afterList) {
		if (words == null)
		{
			return null;
		}
		String[] replaced = new String[words.length];
		for (int i = 0; i < words.length; i++)
		{
			int index = inList(words[i], beforeList);
			replaced[i] = (index >= 0) ? afterList[index] : words[i];
		}
		String phrase = assemblePhrase(replaced);
		if (phrase.isEmpty())
		{
			return new String[0];
		}
		return phrase.split(" ");
	}
	
	/**
	 * Checks to see if the pattern matches the sentence. In other words, 
	 * checks to see that all the words in the pattern are in the sentence 
	 * in the same order as the pattern. If the pattern matches then this
	 * method returns the phrases before, between and after the 
	 * pattern words. If the pattern does not match then null is returned.
	 * 
	 * @param pattern The words to match, in order, in the sentence.
	 * @param sentence Each word in the sentence.
	 * @return The phrases before, between and after the pattern words
	 * 		or null if the pattern does not match the sentence.
	 */	
	public static String [] findPatternInSentence( String [] pattern,
			String [] sentence) {
		if (pattern == null || sentence == null)
		{
			return null;
		}
		int[] positions = new int[pattern.length];
		int start = 0;
		for (int p = 0; p < pattern.length; p++)
		{
			int found = -1;
			for (int s = start; s < sentence.length && found == -1; s++)
			{
				if (sentence[s].equals(pattern[p]))
				{
					found = s;
				}
			}
			if (found == -1)
			{
				return null;
			}
			positions[p] = found;
			start = found + 1;
		}
		String[] phrases = new String[pattern.length + 1];
		int from = 0;
		for (int p = 0; p <= pattern.length; p++)
		{
			int to = (p < pattern.length) ? positions[p] : sentence.length;
			phrases[p] = assemblePhrase(Arrays.copyOfRange(sentence, from, to));
			from = to + 1;
		}
		return phrases;
	}

	/**
	 * Replaces words in the phrase if they are in the Config.POST_PROCESS_BEFORE
	 * with the corresponding words from Config.POST_PROCESS_AFTER.
	 * 
	 * @param phrase One or more words separated by spaces.
	 * @return A string composed of the words from phrase with replacements.
	 */
	public static String prepareUserPhrase( String phrase) {
		if (phrase == null)
		{
			return null;
		}
		String[] words = phrase.trim().split(" ");
		return assemblePhrase(replacePairs(words, Config.POST_PROCESS_BEFORE,
				Config.POST_PROCESS_AFTER));
	}
	
	/**
	 * Prepares a response based on the draftResponse. If draftResponse
	 * contains <1>, <2>, <3> or <4> then the corresponding userPhrase
	 * is substituted for the <1>, <2>, etc.  The userPhrase however must
	 * be prepared by exchanging words that are in Config.POST_PROCESS_BEFORE
	 * with the corresponding words from Config.POST_PROCESS_AFTER.
	 * 
	 * @param draftResponse A response sentence potentially containing <1>, 
	 *             <2> etc.
	 * @param userPhrases An array of phrases from the user input.
	 * @return A string composed of the words from sentence with replacements.
	 */
	public static String prepareResponse( String draftResponse, String []userPhrases) {
		if (draftResponse == null)
		{
			return null;
		}
		String response = draftResponse;
		for (int i = 1; userPhrases != null && i <= userPhrases.length; i++)
		{
			String marker = "<" + i + ">";
			if (response.contains(marker))
			{
				response = response.replace(marker,
						prepareUserPhrase(userPhrases[i - 1]));
			}
		}
		return response;
	}
	
	/**
	 * Looks through Config.RESPONSE_TABLE to find the first pattern 
	 * that matches the words. When a pattern is matched then a response 
	 * is randomly chosen from the corresponding list of responses.
	 * If the response has a parameter denoted with <1>, <2> 
	 * etc. the parameter is replaced with the 0th, 1st, etc String
	 * from the user phrases returned by the findPatternInSentence method.
	 * 
	 * @param words The words of a sentence.
	 * @return The completed response ready to be shown to the user.
	 */
	public static String matchResponse( String [] words) {
		for (int i = 0; i < Config.RESPONSE_TABLE.length; i++)
		{
			String[] phrases = findPatternInSentence(Config.RESPONSE_TABLE[i][0], words);
			if (phrases != null)
			{
				String draft = chooseString(Config.RESPONSE_TABLE[i][1]);
				return prepareResponse(draft, phrases);
			}
		}
		return null;
	}

	/**
	 * Takes the input as a parameter and returns a response. If any of the
	 * QUIT_WORDS are found then null is returned. 
	 * 
	 * @param userInput The problem sentence(s) the user types in.
	 * @return A response string to be shown to the user or null if a QUIT_WORD
	 *         is found.
	 */
	public static String processInput(String userInput) {
		String sentence = initialProcessing(userInput);
		String[] words = (sentence == null) ? new String[0] : sentence.split(" ");
		if (findAnyWords(words, Config.QUIT_WORDS))
		{
			return null;
		}
		words = replacePairs(words, Config.PRE_PROCESS_BEFORE, Config.PRE_PROCESS_AFTER);
		String response = matchResponse(words);
		if (response == null)
		{
			response = chooseString(Config.NO_MATCH_RESPONSES);
		}
		return response;
	}

	/**
	 * This method displays an INITIAL_MESSAGE, accepts typed input, calls
	 * the processInput method, and prints out the response (of processInput)
	 * until the response is null at which point the FINAL_MESSAGE is shown
	 * and the program terminates.
	 */
	public static void interactive() {
		Scanner in = new Scanner(System.in);
		System.out.println(Config.PROGRAM_NAME + Config.INITIAL_MESSAGE);
		while (true)
		{
			System.out.print(Config.USER_NAME);
			if (!in.hasNextLine())
			{
				break;
			}
			String response = processInput(in.nextLine());
			if (response == null)
			{
				break;
			}
			System.out.println(Config.PROGRAM_NAME + response);
		}
		System.out.println(Config.PROGRAM_NAME + Config.FINAL_MESSAGE);
	}
	
	/**
	 * Program execution starts here.
	 * @param args unused
	 */  	
	public static void main(String[] args) {

		interactive();

	}
}
