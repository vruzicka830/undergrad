import java.util.Arrays;
///////////////////////////////////////////////////////////////////////////////
//
// Title:     ElizaTests
// Files:     Eliza.java, ElizaTests.java, Config.java
// Course:    CS302 (Introduction to Programming), Spring 2016,
//            University of Wisconsin-Madison
//
// Authors:   Vincent Ruzicka and Croix Kimmel (pair programming)
//
///////////////////////////////////////////////////////////////////////////////

/**
 * This class contains methods that test the methods in Eliza.java and
 * print whether each test passed or failed.
 *
 * @author Vincent Ruzicka
 * @author Croix Kimmel
 */
public class ElizaTests {
	
	public static void testChooseString() {
		/**
		 * These tests make sure the chooseString
		 * method works properly in the Eliza file.
		 */
		
		//is one of the 3 strings chosen?
		String [] strList = {"The", "happy", "cat"};
		String choice = Eliza.chooseString( strList);
		if ( choice != null && (choice.equals("The") || choice.equals("happy") 
				|| choice.equals("cat"))) {
			System.out.println("testChooseString 1 passed.");
		} else {
			System.out.println("testChooseString 1 failed.");
		}
		
		//if I call it 100 times, are the choices approximately random?
		int countThe = 0;
		int countHappy = 0;
		int countCat = 0;
		for ( int i = 1; i <= 100; i++) {
			choice = Eliza.chooseString( strList);
			if ( choice != null) {
				if ( choice.equals("The")) {
					countThe++;
				} else if ( choice.equals("happy")) {
					countHappy++;
				} else if ( choice.equals("cat")) {
					countCat++;
				}
			}
		}
		if ( countThe >=20 && countThe <= 45 
				&& countHappy >= 20 && countHappy <= 45
				&& countCat >= 20 && countCat <= 45) {
			System.out.println("testChooseString 2 passed. " + countThe
					+ "," + countHappy + "," + countCat);
		} else {
			System.out.println("testChooseString 2 failed. " + countThe
					+ "," + countHappy + "," + countCat);
		}
		
	}
	
	public static void testInList() {
		
		/**
		 * All tests in this method make sure the correct
		 * index is returned when the user inputs a word.
		 */
		
		//is an index returned when a word from the list is chosen?
		String [] quitWords = {"bye","goodbye","quit", "bye"};		
		int index = Eliza.inList( "bye", quitWords);
		if ( index >= 0) {
			System.out.println("testInList 1 passed.");
		} else {
			System.out.println("testInList 1 failed.");
		}
		
		//is an index not returned when a word not in the list is chosen?
		index = Eliza.inList( "seeya", quitWords);
		if ( index == -1) {
			System.out.println("testInList 2 passed.");
		} else {
			System.out.println("testInList 2 failed.");
		}
		
		//is the correct index returned for a word that's not repeated?
		index = Eliza.inList( "quit", quitWords);
		if ( index == 2) {
			System.out.println("testInList 3 passed.");
		} else {
			System.out.println("textInList 3 failed");
		}
		
		//is the first index of a repeated word returned?
		index = Eliza.inList( "bye", quitWords);
		if ( index == 0) {
			System.out.println("testInList 4 passed.");
		} else {
			System.out.println("testInList 4 failed.");
		}
		
		//is -1 returned when the list is null?
		String [] nullList = null;
		index = Eliza.inList( "bye", nullList);
		if ( index == -1) {
			System.out.println("testInList 5 passed.");
		} else {
			System.out.println("testInList 5 failed.");
		}
		
		//is -1 returned when the word is null?
		index = Eliza.inList( null, quitWords);
		if ( index == -1) {
			System.out.println("testInList 6 passed.");
		} else {
			System.out.println("testInList 6 failed.");
		}
		
		//is -1 returned if a word that is the beginning of a word in 
		//the list is chosen, and this beginning part of the word is
		//not in the list?
		index = Eliza.inList( "good", quitWords);
		if ( index == -1) {
			System.out.println("testInList 7 passed.");
		} else {
			System.out.println("testInList 7 failed.");
		}
		
	}
	
	
	public static void testAssemblePhrase() {
		
		/**
		 * If the string array is not null, the first test makes 
		 * sure the method returns a string of concatenated array elements.
		 * Otherwise, if it is null, the method should return the string
		 * "null".
		 */
		
		//Does the method work for this word list?
		String [] words = {"This", "is a", "sentence"};
		String sentence = Eliza.assemblePhrase( words);

		String expectedSentence = "This is a sentence";
		
		if ( sentence.equals( expectedSentence)) {
			System.out.println("testAssembleSentence 1 passed.");
		} else {
			System.out.println("testAssembleSentence 1 failed '" + 
		sentence + "'");
		}
		
		//does this method work for a null parameter?
		String [] nullString = null;
		sentence = Eliza.assemblePhrase( nullString);
		
		if ( Eliza.assemblePhrase(nullString) == null) {
			System.out.println("testAssembleSentence 2 passed.");
		} else {
			System.out.println("testAssembleSentence 2 failed '" + 
		sentence + "'");
		}
		
	}
	
	public static void testFindLongest() {
		
		/**
		 * These tests make sure the longest string is returned
		 * when the findLongest method is called. Test 2 makes
		 * sure that if the string array contains empty strings,
		 * the empty string is returned (since it is shortest).
		 * The last two tests make sure a null string or a string
		 * of length zero returns null.
		 */
		//does the method work for these strings?
		String [] sentences = {"short", "This is longer.", 
				"This is the longest one.", "s"};
		String longest = Eliza.findLongest( sentences);
		if ( longest == sentences[2]) {
			System.out.println("testFindLongest 1 passed.");
		} else {
			System.out.println("testFindLongest 1 failed.");
		}
		
		//does the method work for an array of empty strings?
		String [] sentences2 = {"", ""};
		longest = Eliza.findLongest( sentences2);
		if (longest == sentences2[0]){
			System.out.println("testFindLongest 2 passed.");
		} else{
			System.out.println("testFindLongest 2 failed.");
		}
		
		//does the method work for a null string?
		String [] sentences3 = null;
		longest = Eliza.findLongest( sentences3);
		if (longest == null){
			System.out.println("testFindLongest 3 passed.");
		} else{
			System.out.println("testFindLongest 3 failed.");
		}
		
		//does the method work for an empty array?
		String [] sentences4 = {};
		longest = Eliza.findLongest( sentences4);
		if (longest == null){
			System.out.println("testFindLongest 4 passed.");
		} else{
			System.out.println("testFindLongest 4 failed.");
		}
		
	}
	
	public static void testHowMany() {
		/**
		 * These tests makes sure the correct number is
		 * returned for how many times the specified
		 * substring is found, whether it be null or "".
		 */
		
		//are the correct number of spaces counted?
		int countSpaces = Eliza.howMany( " ", " you me ");
		if ( countSpaces == 3) {
			System.out.println( "testHowMany 1 passed.");
		} else {
			System.out.println( "testHowMany 1 failed.  countSpaces == " 
					+ countSpaces);
		}
		
		//is this string counted the correct number of times?
		int countNum = Eliza.howMany("<2>", "What makes you think I am <2>?");
		if ( countNum == 1) {
			System.out.println( "testHowMany 2 passed.");
		} else {
			System.out.println( "testHowMany 2 failed.  countNum == " 
					+ countNum);
		}
		
		//how many times is this empty string counted?
		//is the length of the string returned?
		countNum = Eliza.howMany( "", "Welcome to earth");
		String s = "Welcome to earth";
		if(countNum == s.length()){
		System.out.println( "testHowMany 3 passed.");
		} else {
		System.out.println( "testHowMany 3 failed.");
		}
		
		//is -1 returned if a null substring is input?
		countNum = Eliza.howMany( null, "Welcome to earth");
		if(countNum == -1){
		System.out.println( "testHowMany 4 passed.");
		} else {
		System.out.println( "testHowMany 4 failed.");
		}
		
		//is -1 returned when the string you look in is null?
		countNum = Eliza.howMany( "", null);
		if(countNum == -1){
		System.out.println( "testHowMany 5 passed.");
		} else {
		System.out.println( "testHowMany 5 failed.");
		}
	}		

	public static void testFilterChars() {
		
		/**
		 * These tests make sure the correct character array
		 * is returned when a string is put into the console,
		 * whether the input be null or "" or any other possible
		 * input.
		 */
		
		
		String userInput = "w? #t   i't e   4t m-s!";
		char [] expectedChars = {'w','!',' ',' ','t',' ',' ',' ','i','\'','t',
				' ','e',' ',' ',' ','4','t',' ','m',' ','s','!'};
		char [] characters = Eliza.filterChars( userInput);
		if ( userInput.length() == characters.length) {
			System.out.println("testFilterChars 1 passed.");
		} else {
			System.out.println("testFilterChars 1 failed.");
		}
		boolean error = false;
		for ( int i = 0; i < expectedChars.length; i++) {
			if ( expectedChars[i] != characters[i]) {
				System.out.print( String.format("characters[%d] '%c' "
						+ "expected '%c'\n", i, characters[i], expectedChars[i]));
				error = true;
			}
		}
		if ( error) {
			System.out.println("testFilterChars 2 failed.");
		} else {
			System.out.println("testFilterChars 2 passed.");
		}
		
		userInput = null;
		characters = Eliza.filterChars( userInput);
		if( characters == null)
			System.out.println("testFilterChars 3 passed.");
		else
			System.out.println("testFilterChars 3 failed");
		
		userInput = "";
		characters = Eliza.filterChars( userInput);
		if( characters.length == userInput.length())
			System.out.println("testFilterChars 4 passed.");
		else
			System.out.println("testFilterChars 4 failed");
		
		userInput = "&";
		characters = Eliza.filterChars( userInput);
		if( characters[0] == ' ')
			System.out.println("testFilterChars 5 passed.");
		else
			System.out.println("testFilterChars 5 failed");
		//additional tests
	}
	
	public static void testRemoveDuplicateSpaces() {
		// their test 
		char [] chars1 = {'a', 't', ' ', '.', ' ', ' ', 'g', ' ', ' ', 'h', ' '};
		Eliza.removeDuplicateSpaces( chars1);
		char [] expectedResult = {'a', 't', ' ', '.', ' ', 'g', ' ', 'h', ' ',
				'\u0000', '\u0000'};

		boolean error = false;
		String errorStr = "";
		for ( int i = 0; i < expectedResult.length; i++) {
			if ( chars1[i] != expectedResult[i]) {
				errorStr += String.format("chars1[%d] '%c' expected '%c'\n", i, chars1[i], expectedResult[i]);
				error = true;
			}
		}
		if ( error) {
			System.out.println("testRemoveDuplicateSpaces 1 failed. " + errorStr);
		} else {
			System.out.println("testRemoveDuplicateSpaces 1 passed.");
		}

		//additional tests

		char [] chars7 = {'a', ' ', ' ', '.', ' ', ' ', 'g', ' ', ' ', 'h', ' '};
		Eliza.removeDuplicateSpaces( chars7);
		char [] expectedResult7 = {'a', ' ', '.', ' ', 'g', ' ', 'h', ' ', '\u0000', '\u0000', '\u0000'};

		boolean error7 = false;
		String errorStr7 = "";
		for ( int i = 0; i < expectedResult7.length; i++) {
			if ( chars7[i] != expectedResult7[i]) {
				errorStr7 += String.format("chars7[%d] '%c' expected '%c'\n", i, chars7[i], expectedResult7[i]);
				error = true;
			}
		}
		if ( error) {
			System.out.println("testRemoveDuplicateSpaces 7 failed. " + errorStr7);
		} else {
			System.out.println("testRemoveDuplicateSpaces 7 passed.");
		}
		
		// croix 8 
		char [] chars8 = {'a', 't', ' ', ' ', ' ', ' ', 'g', ' ', ' ', 'h', ' '};
		Eliza.removeDuplicateSpaces( chars8);
		char [] expectedResult8 = {'a', 't', ' ', 'g', ' ', 'h', ' ', '\u0000', '\u0000', '\u0000', '\u0000'};

		boolean error8 = false;
		String errorStr8 = "";
		for ( int i = 0; i < expectedResult8.length; i++) {
			if ( chars8[i] != expectedResult8[i]) {
				errorStr8 += String.format("chars[%d] '%c' expected '%c'\n", i, chars8[i], expectedResult8[i]);
				error8 = true;
			}
		}
		if ( error8) {
			System.out.println("testRemoveDuplicateSpaces 8 failed. " + errorStr8);
		} else {
			System.out.println("testRemoveDuplicateSpaces 8 passed.");
		}
		

	}
	
	public static void testFindAnyWords() {
		
		/**
		 * These tests ensure that the findAnyWords method
		 * works, whether there are no matching words,
		 * there are multiple matching words, or the string
		 * is empty.
		 */
		String[] someWords = {"Going", "now", "goodbye"};
		boolean found = Eliza.findAnyWords( someWords, Config.QUIT_WORDS);
		if ( found) {
			System.out.println("testFindAnyWords 1 passed.");
		} else {
			System.out.println("testFindAnyWords 1 failed.");
		}
		
		String[] someMoreWords = {"Hello", "how", "are", "you"};
		found = Eliza.findAnyWords( someMoreWords, Config.QUIT_WORDS);
		if ( !found) {
			System.out.println("testFindAnyWords 2 passed.");
		} else {
			System.out.println("testFindAnyWords 2 failed.");
		}
		
		String[] moreWords = {"good", ""};
		found = Eliza.findAnyWords( moreWords, Config.QUIT_WORDS);
		if ( !found) {
			System.out.println("testFindAnyWords 3 passed.");
		} else {
			System.out.println("testFindAnyWords 3 failed.");
		}
		
		String[] moreWords1 = {"goodbye", "byt"};
		found = Eliza.findAnyWords( moreWords1, Config.QUIT_WORDS);
		if ( found) {
			System.out.println("testFindAnyWords 4 passed.");
		} else {
			System.out.println("testFindAnyWords 4 failed.");
		}
		
		String[] moreWords2 = {""};
		found = Eliza.findAnyWords( moreWords2, Config.QUIT_WORDS);
		if ( !found) {
			System.out.println("testFindAnyWords 5 passed.");
		} else {
			System.out.println("testFindAnyWords 5 failed.");
		}
		
//		String[] moreWords3 = null;
//		found = Eliza.findAnyWords( moreWords3, Config.QUIT_WORDS);
//		if ( !found) {
//			System.out.println("testFindAnyWords 6 passed.");
//		} else {
//			System.out.println("testFindAnyWords 6 failed.");
//		}
		
		String[] moreWords4 = {};
		found = Eliza.findAnyWords( moreWords4, Config.QUIT_WORDS);
		if ( !found) {
			System.out.println("testFindAnyWords 7 passed.");
		} else {
			System.out.println("testFindAnyWords 7 failed.");
		}
		
		String[] moreWords5 = {"good"};
		String[] search = null;
		found = Eliza.findAnyWords( moreWords5, search);
		if ( !found) {
			System.out.println("testFindAnyWords 8 passed.");
		} else {
			System.out.println("testFindAnyWords 8 failed.");
		}
		//additional tests
	}
	
	public static void testInitialProcessing() {
		String sentence = Eliza.initialProcessing("What? This isn't the "
					+ "    4th messy-sentence!");
		if ( sentence != null 
				&& sentence.equals( "this isn't the 4th messy sentence")){
			System.out.println("testInitialProcessing 1 passed.");
		} else {
			System.out.println("testInitialProcessing 1 failed:" + sentence);
		}
		
		String sentence1 = Eliza.initialProcessing("???????");
		if(sentence1 == null)
				System.out.println("testInitialProcessing 2 passed.");
		else System.out.println("testInitialProcessing 2 failed");
		
		
		//additional tests
	}
	
	public static void testReplacePairs() {
		String [] someWords = {"i'm", "cant", "recollect"};
		String [] beforeList = {"dont", "cant", "wont", "recollect", "i'm"};
		String [] afterList = {"don't", "can't", "won't", "remember", "i am"};
		String [] result = Eliza.replacePairs( someWords, beforeList, afterList);
		if ( result != null && result[0].equals("i") && result[1].equals("am") 
				&& result[2].equals("can't") && result[3].equals("remember")) {
			System.out.println("testReplacePairs 1 passed.");
		} else {
			System.out.println("testReplacePairs 1 failed.");
		}
	
		//additional tests
		
		
		
		
	}

	public static void testFindPatternInSentence() {
		String [] pattern1 = { "computer"};
		String [] sentence1 = {"are", "you", "a", "computer"};
		
		String [] matches = Eliza.findPatternInSentence( pattern1, sentence1);
		if ( matches != null && matches.length == 2 
				&& matches[0].equals( "are you a") && matches[1].equals("")) {
			System.out.println("testFindPatternInSentence 1 passed.");
		} else {
			System.out.println("testFindPatternInSentence 1 failed.");
			System.out.println( Arrays.toString(matches));
		}
		
		String [] pattern2 = { "computer"};
		String [] sentence2 = {"computer", "are", "you"};
		
		matches = Eliza.findPatternInSentence( pattern2, sentence2);
		if ( matches != null && matches.length == 2 && matches[0].equals("") 
				&& matches[1].equals( "are you")) {
			System.out.println("testFindPatternInSentence 2 passed.");
		} else {
			System.out.println("testFindPatternInSentence 2 failed.");
			System.out.println( Arrays.toString(matches));
		}
		
		String [] pattern5 = { "computer"};
		String [] sentence5 = {"does", "that", "computer", "on", "your", 
					"desk", "work"};
		matches = Eliza.findPatternInSentence( pattern5, sentence5);
		if ( matches != null && matches.length == 2 
				&& matches[0].equals( "does that") 
				&& matches[1].equals( "on your desk work")) {
			System.out.println("testFindPatternInSentence 3 passed.");
		} else {
			System.out.println("testFindPatternInSentence 3 failed.");
			System.out.println( Arrays.toString(matches));
		}

		String [] pattern6 = {"you", "me"};
		String [] sentence6 = {"why", "don't", "you", "like",  "me"};
		matches = Eliza.findPatternInSentence( pattern6, sentence6);
		if ( matches != null && matches.length == 3 
				&& matches[0].equals( "why don't") 
				&& matches[1].equals( "like") && matches[2].equals("")) {
			System.out.println("testFindPatternInSentence 4 passed.");
		} else {
			System.out.println("testFindPatternInSentence 4 failed.");
			System.out.println( Arrays.toString(matches));
		}
		
		String [] pattern7 = {"you", "me"};
		String [] sentence7 = {"me", "don't", "like", "you"};
		matches = Eliza.findPatternInSentence( pattern7, sentence7);
		if ( matches == null) {
			System.out.println("testFindPatternInSentence 5 passed.");
		} else {
			System.out.println("testFindPatternInSentence 5 failed.");
			System.out.println( Arrays.toString(matches));
		}
		
		//additional tests
		
	
		
	}
	
	public static void testPrepareUserPhrase()  {
		String someWords = "i'm happy";
		String result = Eliza.prepareUserPhrase( someWords);
		if ( result != null && result.equals("you are happy")) {
			System.out.println("testPrepareUserPhrase 1 passed.");
		} else {
			System.out.println("testPrepareUserPhrase 1 failed. '" + result + "'");
		}
		
		//additional tests
	}
	
	public static void testPrepareResponse() {
		String draftResponse = "Really, <3>?";
		String []userPhrases = {"", "", "about my dog"};
		String response = Eliza.prepareResponse( draftResponse, userPhrases);
		
		String expectedResponse = "Really, about your dog?";
		
		if ( response.equals( expectedResponse)) {
			System.out.println("testPrepareResponse 1 passed.");
		} else {
			System.out.println("testPrepareResponse 1 failed. '" + response + "'");
		}
		
		//additional tests
		
		// tests multiple user phrases, <2> instead of <3> 
		String draftResponse2 = "Really, <2>?";
		String []userPhrases2 = {"how so", "i'm going to the party", "about my dog"};
		String response2 = Eliza.prepareResponse( draftResponse2, userPhrases2);
		
		String expectedResponse2 = "Really, you are going to the party?";
		
		if ( response2.equals( expectedResponse2)) {
			System.out.println("testPrepareResponse 2 passed.");
		} else {
			System.out.println("testPrepareResponse 2 failed. '" + response2 + "'");
		}
		
		
		
	}
	
	public static void testMatchResponse() {
		String []words1 = {"are", "you", "a", "computer"};
		String response1 = Eliza.matchResponse( words1);
		if ( Eliza.inList( response1, Config.RESPONSE_TABLE[0][1]) >= 0) {
			System.out.println("testMatchResponse 1 passed.");
		} else {
			System.out.println("testMatchResponse 1 failed.");
		}
		
		String []words2 = {"you", "are", "like", "my", "father"};
		String response2 = Eliza.matchResponse( words2);
		if ( response2 != null && response2.contains( "like your father")) {
			System.out.println("testMatchResponse 2 passed.");
		} else {
			System.out.println("testMatchResponse 2 failed.");
		}
		
		//additional tests
		
		System.out.println(response1); 
		System.out.println(response2); 
	}
	
	
	
	private static void testProblem(String problem) {
		//supporting method for testProcessInput
		System.out.println("Patient:  " + problem);
		System.out.println("Eliza: " + Eliza.processInput( problem));
	}
	
	public static void testProcessInput() {
		//note: the responses may vary as they are randomly selected and the 
		//random generator results will vary based on the previous times it 
		//has been called. Therefore, see if each response is appropriate.
		
		//The following are selected phrases from: 
		//http://web.stanford.edu/group/SHR/4-2/text/dialogues.html
		testProblem("Men are all alike.");
		testProblem("They're always bugging us about something specific or other.");
		testProblem("Well, my boyfriend made me come here.");
		testProblem("He says I'm depressed much of the time.");
		testProblem("It's true. I'm unhappy.");
		testProblem("I need some help, that much seems certain.");
		testProblem("Perhaps I could learn to get along with my mother.");
		testProblem("My mother takes care of me.");
		testProblem("My father.");
		testProblem("You are like my father in some ways.");
		testProblem("You are not very aggressive but I think you don't want me" 
				+ " to notice that.");
		testProblem("You don't argue with me.");
		testProblem("You are afraid of me.");
		testProblem("My father is afraid of everybody.");
		testProblem("Bullies.");
	}
	
	public static void main(String[] args) {
		//feel free to comment out tests that are not of current interest
		//in order to focus on certain tests.  Eventually, all the tests
		//should run successfully.

		testChooseString();
		
		testInList();						// passed 7/7 
		testAssemblePhrase();				// passed 2/2 
		testFindLongest();					// passed 4/4 
		testHowMany();						// passed 5/5 

		testFilterChars();					// passed 5/5 
		testRemoveDuplicateSpaces();		// passed 2/2 
		testFindAnyWords();					// passed 8/8 
		testInitialProcessing();			// passed 2/2 

		testReplacePairs();					// passed 1/1 
		testFindPatternInSentence();		// passed 5/5 
		testPrepareUserPhrase();			// passed 1/1  
		testPrepareResponse();				// passed 2/2

//		testMatchResponse();
//		testProcessInput();

	}
}
