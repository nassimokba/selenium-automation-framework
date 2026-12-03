package com.nassimokba.steps;

import com.nassimokba.cucumber.utils.DataTableHelper;
import com.nassimokba.utils.DateUtils;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import org.testng.Assert;

public class RoomPageSteps extends BaseStep {

    @And("I land in the room page")
    public void roomPage() {
        shadyMeadows.roomPage().waitForPageToBeLoaded();
    }

    @And("I select a date {int} days in the future for the booking")
    public void iSelectADate(int daysAhead) {
        shadyMeadows.roomPage().selectDate(daysAhead);
    }

    @And("I click the button to {word} the reservation process")
    public void clickReserveNow(String action) {
        if (action.equalsIgnoreCase("start")) shadyMeadows.roomPage().startReservation();
        else if (action.equalsIgnoreCase("finish")) shadyMeadows.roomPage().confirmReservation();
        else throw new IllegalArgumentException(String.format("%s action not recognized", action));
    }

    @And("I enter booking information:")
    public void enterBookingInformation(DataTable bookingInformation) {
        int rowCount = DataTableHelper.rowCount(bookingInformation);
        for (int row = 0; row < rowCount; ++row) {
            String firstName = DataTableHelper.getColumnFromRow(bookingInformation, "FIRST_NAME", row);
            if (firstName != null) shadyMeadows.roomPage().enterFirstName(firstName);

            String lastName = DataTableHelper.getColumnFromRow(bookingInformation, "LAST_NAME", row);
            if (lastName != null) shadyMeadows.roomPage().enterLastName(lastName);

            String email = DataTableHelper.getColumnFromRow(bookingInformation, "EMAIL", row);
            if (email != null) shadyMeadows.roomPage().enterEmail(email);

            String phone = DataTableHelper.getColumnFromRow(bookingInformation, "PHONE", row);
            if (phone != null) shadyMeadows.roomPage().enterPhone(phone);
        }
    }

    @Then("I get an error message because of the missing fields")
    public void isErrorMessageShown() throws InterruptedException {
        boolean isErrorMessageShown = shadyMeadows.roomPage().isErrorMessageShown();
        Thread.sleep(2000);
        Assert.assertTrue(isErrorMessageShown);
    }

    @Then("I get the booking confirmation with the booking dates")
    public void bookingConfirmation() {
        String[] bookingDates = shadyMeadows.roomPage().getBookingDates();
        String checkin = bookingDates[0];
        String checkout = bookingDates[1];

        String checkinFromTestData = DateUtils.formatDate(String.valueOf(getTestData(CHECKIN)), DateUtils.DD_MM_YYYY, DateUtils.YYYY_MM_DD);
        String checkoutFromTestData = DateUtils.formatDate(String.valueOf(getTestData(CHECKOUT)), DateUtils.DD_MM_YYYY, DateUtils.YYYY_MM_DD);

        Assert.assertNotNull(bookingDates);
        Assert.assertEquals(checkin, checkinFromTestData);
        Assert.assertEquals(checkout, checkoutFromTestData);
    }
}
