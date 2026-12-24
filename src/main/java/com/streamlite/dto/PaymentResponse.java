
	package com.streamlite.dto;

	public class PaymentResponse {

	    private String orderId;
	    private int amount;
	    private String currency;
	    private String keyId;

	    public String getOrderId() {
	        return orderId;
	    }

	    public void setOrderId(String orderId) {
	        this.orderId = orderId;
	    }

	    public int getAmount() {
	        return amount;
	    }

	    public void setAmount(int amount) {
	        this.amount = amount;
	    }

	    public String getCurrency() {
	        return currency;
	    }

	    public void setCurrency(String currency) {
	        this.currency = currency;
	    }

	    public String getKeyId() {
	        return keyId;
	    }

	    public void setKeyId(String keyId) {
	        this.keyId = keyId;
	    }
	}

