package pl.kkubiak.metals.api.controller;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import pl.kkubiak.metals.api.dto.PriceSignalDto;
import pl.kkubiak.metals.service.PriceSignalService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class PriceController {

    PriceSignalService priceSignalService;

    public PriceController(PriceSignalService priceSignalService) {
        this.priceSignalService = priceSignalService;
    }

    @PostMapping("/new-price")
    public void newPrice(@Valid @RequestBody PriceSignalDto priceSignalDto) {
        priceSignalService.newPrice(priceSignalDto);
    }
}
