package org.example.clinicarestauracao.Domain.Enums;

public enum ArrivalType
{
    RESGATE ("resgate"),
    ABORDAGEM ("abordagem"),
    FAMILIA ("família"),
    VOLUNTARIO ("voluntário");

    private final String value;

    ArrivalType(String value)
    {
        this.value = value;
    }
}
