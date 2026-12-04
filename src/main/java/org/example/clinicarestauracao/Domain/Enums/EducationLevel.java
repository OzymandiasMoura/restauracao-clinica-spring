package org.example.clinicarestauracao.Domain.Enums;

import lombok.Getter;

@Getter
public enum EducationLevel
{
    NAO_INFORMADA ("não informada"),
    SEM_ESCOLARIZACAO_FORMAL("sem escolaridade formal"),
    ENSINO_FUNDAMENTAL_INCOMPLETO ("ensino fundamental incompleto"),
    ENSINO_FUNDAMENTAL_COMPLETO ("ensino fundamental completo"),
    ENSINO_MEDIO_INCOMPLETO ("ensino médio incompleto"),
    ENSINO_MEDIO_COMPLETO ("ensino médio completo"),
    ENSINO_SUPERIOR_INCOMPLETO ("ensino superior incompleto"),
    ENSINO_SUPERIOR_COMPLETO ("ensino superior completo"),
    POS_GRADUACAO ("pós-graduação");

    private final String value;

    EducationLevel(String value)
    {
        this.value = value;
    }
}
