package com.study.batch_partice.learning;

import java.math.BigDecimal;

public class BigDecimalVsDoubleDemo {

	public static void main(String[] args) {
		double doubleBasePremium = 0.1;
		double doubleRiderPremium = 0.2;
		System.out.println("double sum: " + (doubleBasePremium + doubleRiderPremium));

		BigDecimal decimalBasePremium = new BigDecimal("0.1");
		BigDecimal decimalRiderPremium = new BigDecimal("0.2");
		System.out.println("BigDecimal sum: " + decimalBasePremium.add(decimalRiderPremium));
	}
}
