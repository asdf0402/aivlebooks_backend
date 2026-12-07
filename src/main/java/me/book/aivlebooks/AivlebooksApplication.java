package me.book.aivlebooks;

import me.book.aivlebooks.domain.Book;
import me.book.aivlebooks.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AivlebooksApplication {

    public static void main(String[] args) {
        SpringApplication.run(AivlebooksApplication.class, args);
    }

    @Bean
    CommandLineRunner init(BookRepository bookRepository) {
        return (String[] args) -> {
            if (bookRepository.count() > 0) {
                return;
            }

            Book b1 = new Book();
            b1.setTitle("자바의 정석");
            b1.setAuthor("남궁성");
            b1.setCategory("과학");
            b1.setContent("자바의 기초부터 객체지향, 컬렉션, 스트림까지 다루는 입문서입니다.");
            bookRepository.save(b1);

            Book b2 = new Book();
            b2.setTitle("Spring Boot 입문");
            b2.setAuthor("임한울");
            b2.setCategory("과학");
            b2.setContent("스프링 부트와 JPA를 활용해 웹 애플리케이션을 빠르게 구축하는 방법을 다룹니다.");
            bookRepository.save(b2);

            Book b3 = new Book();
            b3.setTitle("자바 웹 개발");
            b3.setAuthor("임한울");
            b3.setCategory("과학");
            b3.setContent("MVC 패턴과 REST API 설계 원리를 실전 예제로 익히는 백엔드 개발서입니다.");
            bookRepository.save(b3);
        };
    }
}
