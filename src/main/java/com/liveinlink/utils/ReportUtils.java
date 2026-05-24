package com.liveinlink.utils;

import com.aventstack.extentreports.Status;
import com.liveinlink.enums.LogLevelEnum;
import com.liveinlink.listeners.TestListener;

public class ReportUtils {

    private static ReportUtils instance;

    private ReportUtils() {}

    public static ReportUtils getInstance() {
        if (instance == null) instance = new ReportUtils();
        return instance;
    }

    public void reportStep(String message, LogLevelEnum level) {
        if (TestListener.getTest() == null) return;
        switch (level) {
            case PASS:
                TestListener.getTest().log(Status.PASS, message);
                break;
            case FAIL:
                TestListener.getTest().log(Status.FAIL, message);
                break;
            case WARNING:
                TestListener.getTest().log(Status.WARNING, message);
                break;
            case SKIP:
                TestListener.getTest().log(Status.SKIP, message);
                break;
            default:
                TestListener.getTest().log(Status.INFO, message);
        }
    }
}
