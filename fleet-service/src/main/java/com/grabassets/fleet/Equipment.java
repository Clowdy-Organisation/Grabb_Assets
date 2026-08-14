package com.grabassets.fleet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class Equipment {
    public UUID id;
    public UUID categoryId;
    public String assetTag;
    public String name;
    public String make;
    public String model;
    public String serialNumber;
    public String status;
    public BigDecimal currentHours;
    public BigDecimal purchaseCost;
    public LocalDate purchaseDate;
}