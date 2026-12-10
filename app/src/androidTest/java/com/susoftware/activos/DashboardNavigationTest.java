package com.susoftware.activos;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

@RunWith(AndroidJUnit4.class)
public class DashboardNavigationTest {

    @Rule
    public ActivityScenarioRule<DashboardActivity> dashboardActivityRule =
            new ActivityScenarioRule<>(DashboardActivity.class);

    @Test
    public void dashboardNavigatesToAssets() {
        onView(withId(R.id.btnActivos)).perform(click());
        onView(withId(R.id.recyclerActivos)).check(matches(isDisplayed()));
    }
}
