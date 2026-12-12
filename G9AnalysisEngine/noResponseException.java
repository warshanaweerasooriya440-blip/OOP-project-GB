package com.feedback.analysis;
/*
If the values are null or empty, this will be used to thrown an exception
to say that statistical calculations cannot be be performed.
*/
public class noResponseException extends Exception{

    public noResponseException(String test){
        super(test);
    }
}
