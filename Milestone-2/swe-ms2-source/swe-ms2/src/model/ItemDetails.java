package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ItemDetails {
private String itemId;
private String barcode;
private String name;
private BigDecimal price;
private String manufacturer;
private String placeOfOrigin;
private LocalDate expirationDate;
private String comments;

public ItemDetails(String itemId, String barcode, String name, BigDecimal price, String manufacturer, String placeOfOrigin, LocalDate expirationDate, String comments ) {
    this.itemId = itemId;
    this.barcode = barcode;
    this.name = name;
    this.price = price;
    this.manufacturer = manufacturer;
    this.placeOfOrigin = placeOfOrigin;
    this.expirationDate = expirationDate;
    this.comments = comments;
}

public String getItemId() {
	return itemId;
}

public void setItemId(String itemId) {
	this.itemId = itemId;
}

public String getBarcode() {
	return barcode;
}

public void setBarcode(String barcode) {
	this.barcode = barcode;
}

public String getName() {
	return name;
}

public void setName(String name) {
	this.name = name;
}

public BigDecimal getPrice() {
	return price;
}

public void setPrice(BigDecimal price) {
	this.price = price;
}

public String getManufacturer() {
	return manufacturer;
}

public void setManufacturer(String manufacturer) {
	this.manufacturer = manufacturer;
}

public String getPlaceOfOrigin() {
	return placeOfOrigin;
}

public void setPlaceOfOrigin(String placeOfOrigin) {
	this.placeOfOrigin = placeOfOrigin;
}

public LocalDate getExpirationDate() {
	return expirationDate;
}

public void setExpirationDate(LocalDate expirationDate) {
	this.expirationDate = expirationDate;
}

public String getComments() {
	return comments;
}

public void setComments(String comments) {
	this.comments = comments;
}
}

