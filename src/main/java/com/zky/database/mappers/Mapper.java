package com.zky.database.mappers;

public interface Mapper<FirstClass, SecondClass> {
    
    SecondClass mapTo(FirstClass firstClass);

    FirstClass mapFrom(SecondClass secondClass);
}
