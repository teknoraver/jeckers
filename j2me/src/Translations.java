import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Hashtable;

// $VF: renamed from: a
final class Translations {
	// $VF: renamed from: a java.util.Hashtable
	private static Hashtable strings;

	// $VF: renamed from: a (java.lang.String) void
	static void setLanguage(String language) {
		try {
			if (language.equals("en"))
				strings = null;
			else {
				Class objectClass = new Object().getClass();
				InputStreamReader reader = new InputStreamReader(objectClass.getResourceAsStream("/strings." + language), "UTF-8");
				boolean endOfFile = false;
				strings = new Hashtable();

				label56:
				while (!endOfFile) {
					StringBuffer key = new StringBuffer();

					int keyChar;
					for (int keyLength = 0; keyLength < 80 && (keyChar = reader.read()) != 124; keyLength++) {
						if (keyChar == 10)
							continue label56;

						if (keyChar == -1)
							return;

						key.append((char)keyChar);
					}

					StringBuffer translation = new StringBuffer();

					int translationChar;
					for (int translationLength = 0; translationLength < 80 && (translationChar = reader.read()) != 10; translationLength++)
						if (translationChar == -1)
							endOfFile = true;
						else
							translation.append((char)translationChar);

					strings.put(key.toString(), translation.toString());
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
			strings = null;
		}
	}

	// $VF: renamed from: b (java.lang.String) java.lang.String
	static String translate(String text) {
		if (strings != null) {
			String translation = (String)strings.get(text);
			if (translation != null)
				return translation;

			new StringBuffer().append("Warning: unknown string \"").append(text).append('"').toString();
		}

		return text;
	}
}
