package org.example.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionResult {
    private double convertedAmount;
    private double rate;
    private String fromCurrency;
    private String toCurrency;
}
