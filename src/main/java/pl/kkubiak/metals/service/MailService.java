package pl.kkubiak.metals.service;

import org.springframework.stereotype.Service;

@Service
public class MailService {
    //Tutaj warto by zrobić extend do wysyłki różnych notyfikacji, ale nie ma tego w treści zadania więc jest uproszczone
    public void send(String to, String title, String content) {
        System.out.println("MAIL → " + to);
        System.out.println("TITLE → " + title);
        System.out.println("CONTENT → " + content);
        System.out.println("--------------");
    }
}
