package com.example.csvutil;

import com.example.csvutil.utils.Levenshtein;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Optional;

@SpringBootApplication
public class CsvutilApplication {

	public static void main(String[] args) {
		Levenshtein levenshtein = new Levenshtein();
		HeaderMatcher matcher = new HeaderMatcher(levenshtein);
		matcher.registerHeader("user", "usr", "username", "user_name");
		matcher.registerHeader("email", "mail", "e-mail", "email_addr");
		String[] csvHeaders = {
				"usr",
				"user_nme",
				"emai1",
				"phone_num"
		};
		System.out.println("Processing Headers");
		for (String header : csvHeaders) {
			Optional<String> result = matcher.matchHeader(header);
			if (result.isPresent()) {
				System.out.println("Accepted: '" + header + "' -> " + result.get());
			} else {
				System.out.println("Unknown Header: '" + header + "'");
			}
		}
	}

}
