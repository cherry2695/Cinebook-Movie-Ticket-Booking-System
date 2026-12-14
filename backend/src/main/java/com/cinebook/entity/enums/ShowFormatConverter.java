package com.cinebook.entity.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ShowFormatConverter implements AttributeConverter<ShowFormat, String> {
    @Override
    public String convertToDatabaseColumn(ShowFormat attribute) {
        return attribute == null ? null : attribute.getLabel();
    }

    @Override
    public ShowFormat convertToEntityAttribute(String dbData) {
        return dbData == null ? null : ShowFormat.fromLabel(dbData);
    }
}
