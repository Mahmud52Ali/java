package coursehub;

import coursehub.demo.Task01StackTrace;
import coursehub.demo.Task02ExceptionChoices;
import coursehub.demo.Task03EnrollmentException;
import coursehub.demo.Task04Finally;
import coursehub.demo.Task05Resources;
import coursehub.demo.Task06ImportBoundary;
import coursehub.demo.Task07FailureChoice;
import coursehub.demo.Task08Aaa;
import coursehub.demo.Task09CourseHours;
import coursehub.demo.Task10CourseCode;
import coursehub.demo.Task11RejectedEnrollment;
import coursehub.demo.Task12StableTests;
import coursehub.demo.Task13DecisionTable;
import coursehub.demo.Task14ImportFailures;
import coursehub.demo.Task15ErrorBoundary;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Task01StackTrace.run();
        Task02ExceptionChoices.run();
        Task03EnrollmentException.run();
        Task04Finally.run();
        Task05Resources.run();
        Task06ImportBoundary.run();
        Task07FailureChoice.run();
        Task08Aaa.run();
        Task09CourseHours.run();
        Task10CourseCode.run();
        Task11RejectedEnrollment.run();
        Task12StableTests.run();
        Task13DecisionTable.run();
        Task14ImportFailures.run();
        Task15ErrorBoundary.run();
    }
}
