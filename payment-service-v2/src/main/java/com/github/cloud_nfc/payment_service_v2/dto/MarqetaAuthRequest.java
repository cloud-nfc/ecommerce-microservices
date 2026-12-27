package com.github.cloud_nfc.payment_service_v2.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MarqetaAuthRequest {

	@JsonProperty("card_token")
	private String cardToken;

	@JsonProperty("amount")
	private BigDecimal amount;

	@JsonProperty("card_acceptor") 
	private CardAcceptor cardAcceptor; // Merchant ID

	@JsonProperty("network")
	private String network; // VISA

	@JsonProperty("descriptor")
	private String descriptor; // description that shows in visa statement
	
	public MarqetaAuthRequest() {
	}
	
	public MarqetaAuthRequest(String cardToken, BigDecimal amount, CardAcceptor cardAcceptor, String network, String descriptor) {
		this.cardToken = cardToken;
		this.amount = amount;
		this.cardAcceptor = cardAcceptor;
		this.network = network;
		this.descriptor = descriptor;
	}



	public String getCardToken() {
		return cardToken;
	}

	public void setCardToken(String cardToken) {
		this.cardToken = cardToken;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public CardAcceptor getCardAcceptor() {
		return cardAcceptor;
	}

	public void setCardAcceptor(CardAcceptor cardAcceptor) {
		this.cardAcceptor = cardAcceptor;
	}

	public String getNetwork() {
		return network;
	}

	public void setNetwork(String network) {
		this.network = network;
	}

	public String getDescriptor() {
		return descriptor;
	}

	public void setDescriptor(String descriptor) {
		this.descriptor = descriptor;
	}

	@Override
	public String toString() {
		return "MarqetaAuthRequest [cardToken=" + cardToken + ", amount=" + amount + ", cardAcceptor=" + cardAcceptor
				+ ", network=" + network + ", descriptor=" + descriptor + "]";
	}

}