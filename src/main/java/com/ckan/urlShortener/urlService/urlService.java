package com.ckan.urlShortener.urlService;

import com.ckan.urlShortener.entity.Url;
import com.ckan.urlShortener.repository.urlRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class urlService {

    private final urlRepository urlRepository;
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMOPQRSTUVWXYZ1234567890";
    private static final int LENGTH = 6;

    @Transactional
    public Url shortenUrl(String originalUrl){

        var existingUrl = urlRepository.findByOriginalUrl(originalUrl);
        if(existingUrl.isPresent()){
            return existingUrl.get();
        }

        String shortCode = "";

        do{
            shortCode = generateShortCode();
        }while (urlRepository.findByShortCode(shortCode).isPresent());

        return urlRepository.save(new Url(originalUrl, shortCode));
    }

    @Transactional
    public Optional<Url> getOriginalUrl(String shortCode){
        var url = urlRepository.findByShortCode(shortCode);
        if(url.isPresent()){
            var urlEntity = url.get();
            urlEntity.setClicks(urlEntity.getClicks() + 1);
            urlRepository.save(urlEntity);
            return Optional.of(urlEntity);
        }
        return Optional.empty();
    }

    public List<Url> getAllUrls(){
        return urlRepository.findAll();
    }

    public Url getUrlByShortCode(String shortCode){
        return urlRepository.findByShortCode(shortCode).orElseThrow();
    }

    public void deleteUrl(Long id){
        urlRepository.deleteById(id);
    }

    private String generateShortCode(){

        var random = new Random();
        var sb = new StringBuilder(LENGTH);

        for(int i = 0; i < LENGTH; i++){
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }

        return sb.toString();

    }

}
