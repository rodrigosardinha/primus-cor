package br.gov.rio.cor.primus.dominio;

import java.util.Calendar;

public enum EnumDiasDaSemana {

	DOMINGO("Domingo","Dom",Calendar.SUNDAY),
    SEGUNDA("Segunda-feira","2ª",Calendar.MONDAY),
    TERCA("Terça-feira","3ª",Calendar.TUESDAY),
    QUARTA("Quarta-feira","4ª",Calendar.WEDNESDAY),
    QUINTA("Quinta-feira","5ª",Calendar.THURSDAY),
    SEXTA("Sexta-feira","6ª",Calendar.FRIDAY),
    SABADO("Sábado","Sab",Calendar.SATURDAY) ;
    
    private String label, abreviado;
    private Integer dayOfWeek;

    private EnumDiasDaSemana(String label, String abreviado, Integer dayOfWeek) {
        this.label = label;
        this.abreviado = abreviado;
        this.dayOfWeek = dayOfWeek;
    }

    public String getLabel() {
        return label;
    }
    
    public String getAbreviado(){
    	return this.abreviado;
    }
    
    public Integer getDayOfWeek(){
    	return this.dayOfWeek;
    }

}
