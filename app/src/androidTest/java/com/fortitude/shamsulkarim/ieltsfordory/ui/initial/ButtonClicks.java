package com.fortitude.shamsulkarim.ieltsfordory.ui.initial;


import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withClassName;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.fortitude.shamsulkarim.ieltsfordory.ui.initial.utils.TestUtils.withRecyclerView;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.is;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.test.espresso.DataInteraction;
import androidx.test.espresso.ViewInteraction;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.fortitude.shamsulkarim.ieltsfordory.R;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@LargeTest
@RunWith(AndroidJUnit4.class)
public class ButtonClicks {

    @Rule
    public ActivityScenarioRule<SplashScreen> mActivityScenarioRule =
            new ActivityScenarioRule<>(SplashScreen.class);

    @Test
    public void buttonClicks() throws InterruptedException {

        Thread.sleep(4000L);
        ViewInteraction fancyButton = onView(
                allOf(withId(R.id.skip)));
        fancyButton.perform(click());

        ViewInteraction cardView = onView(
                allOf(withId(R.id.beginner_card_home),
                        childAtPosition(
                                childAtPosition(
                                        withClassName(is("androidx.constraintlayout.widget.ConstraintLayout")),
                                        2),
                                2),
                        isDisplayed()));
        cardView.perform(click());

        ViewInteraction actionMenuItemView = onView(
                allOf(withId(R.id.profile_menu_settings), withContentDescription("Settings"),
                        childAtPosition(
                                childAtPosition(
                                        withId(R.id.start_training_toolbar),
                                        1),
                                0)));
        actionMenuItemView.perform(scrollTo(), click());


        pressBack();
        pressBack();

        ViewInteraction fancyButton2 = onView(
                allOf(withId(R.id.word_button),
                        childAtPosition(
                                allOf(withId(R.id.bottom_background),
                                        childAtPosition(
                                                withClassName(is("android.widget.RelativeLayout")),
                                                1)),
                                1),
                        isDisplayed()));
        fancyButton2.perform(click());

        clickOnSpinnerItem(0);

        clickRecyclerViewButton(0,R.id.new_recycler_view ,R.id.favorite_speaker);
        clickRecyclerViewButton(0,R.id.new_recycler_view ,R.id.favorite);
        clickRecyclerViewButton(1,R.id.new_recycler_view ,R.id.favorite);
        clickRecyclerViewButton(2,R.id.new_recycler_view ,R.id.favorite);



        clickOnSpinnerItem(1);

        clickRecyclerViewButton(0,R.id.new_recycler_view ,R.id.favorite_speaker);
        clickRecyclerViewButton(0,R.id.new_recycler_view ,R.id.favorite);
        clickRecyclerViewButton(1,R.id.new_recycler_view ,R.id.favorite);
        clickRecyclerViewButton(2,R.id.new_recycler_view ,R.id.favorite);



        clickOnSpinnerItem(2);

        clickRecyclerViewButton(0,R.id.new_recycler_view ,R.id.favorite_speaker);
        clickRecyclerViewButton(0,R.id.new_recycler_view ,R.id.favorite);
        clickRecyclerViewButton(1,R.id.new_recycler_view ,R.id.favorite);
        clickRecyclerViewButton(2,R.id.new_recycler_view ,R.id.favorite);


        clickOnFavoriteFragment();

        clickRecyclerViewButton(0,R.id.recycler_view_favorite_words ,R.id.favorite_speaker);
        clickRecyclerViewButton(0,R.id.recycler_view_favorite_words ,R.id.favorite_favorite);
        clickRecyclerViewButton(1,R.id.recycler_view_favorite_words ,R.id.favorite_favorite);
        clickRecyclerViewButton(2,R.id.recycler_view_favorite_words ,R.id.favorite_favorite);


        practiceFabClick();


        pressBack();

        ViewInteraction appCompatButton = onView(
                allOf(withId(com.yarolegovich.lovelydialog.R.id.ld_btn_yes), withText("OK"),
                        childAtPosition(
                                childAtPosition(
                                        withClassName(is("android.widget.LinearLayout")),
                                        2),
                                3),
                        isDisplayed()));
        appCompatButton.perform(click());

        profileFragmentClick();
//        rateAppClick();
//        Thread.sleep(4000L);
//        pressBack();
//
//        reportABugClick();
//        Thread.sleep(4000L);
//        pressBack();

        settingsClick();

        clickOnSpinnerItem(0,R.id.wps_spinner);
        clickOnSpinnerItem(1,R.id.wps_spinner);
        clickOnSpinnerItem(2,R.id.wps_spinner);

        clickOnSpinnerItem(0,R.id.rps_spinner);
        clickOnSpinnerItem(1,R.id.rps_spinner);
        clickOnSpinnerItem(2,R.id.rps_spinner);


        clickOnSpinnerItem(0,R.id.image_quality_spinner);
        clickOnSpinnerItem(1,R.id.image_quality_spinner);
        clickOnSpinnerItem(2,R.id.image_quality_spinner);


//        privacyPolicyClick();
//        Thread.sleep(4000L);
//        pressBack();

        saveClick();
    }

    private static void saveClick() {
        ViewInteraction fancyButton21 = onView(
                allOf(withId(R.id.ns_save)));
        fancyButton21.perform(click());
    }

    private static void privacyPolicyClick() {
        ViewInteraction cardView2 = onView(
                allOf(withId(R.id.privacy_policy_card),
                        childAtPosition(
                                childAtPosition(
                                        withClassName(is("android.widget.ScrollView")),
                                        0),
                                6)));
        cardView2.perform(scrollTo(), click());
    }

    private static void settingsClick() {
        ViewInteraction actionMenuItemView3 = onView(
                allOf(withId(R.id.profile_menu_settings), withContentDescription("Settings"),
                        childAtPosition(
                                childAtPosition(
                                        withId(R.id.profile_toolbar),
                                        1),
                                2),
                        isDisplayed()));
        actionMenuItemView3.perform(click());
    }

    private static void reportABugClick() {
        ViewInteraction fancyButton20 = onView(
                allOf(withId(R.id.report_bug), withText("REPORT A BUG"),
                        childAtPosition(
                                childAtPosition(
                                        withClassName(is("android.widget.ScrollView")),
                                        0),
                                8)));
        fancyButton20.perform(scrollTo(), click());
    }

    private static void rateAppClick() {
        ViewInteraction actionMenuItemView2 = onView(
                allOf(withId(R.id.menu_item_rate), withText("Rate App"),
                        childAtPosition(
                                childAtPosition(
                                        withId(R.id.profile_toolbar),
                                        1),
                                0),
                        isDisplayed()));
        actionMenuItemView2.perform(click());
    }

    private static void profileFragmentClick() {
        ViewInteraction fancyButton19 = onView(
                allOf(withId(R.id.profile_button),
                        childAtPosition(
                                allOf(withId(R.id.bottom_background),
                                        childAtPosition(
                                                withClassName(is("android.widget.RelativeLayout")),
                                                1)),
                                4),
                        isDisplayed()));
        fancyButton19.perform(click());
    }

    private static void practiceFabClick() {
        ViewInteraction floatingActionButton = onView(
                allOf(withId(R.id.fab_favorite),
                        childAtPosition(
                                childAtPosition(
                                        withId(R.id.frag),
                                        0),
                                7),
                        isDisplayed()));
        floatingActionButton.perform(click());
    }

    private static void clickRecyclerViewButton(int position,int recyclerviewId, int buttonId) {
        ViewInteraction button = onView(withRecyclerView(recyclerviewId)
                .atPositionOnView(position, buttonId));
        button.perform(click());
    }
    private static void clickOnSpinnerItem(int position) {
        ViewInteraction appCompatSpinner = onView(
                allOf(withId(R.id.word_spinner)));
        appCompatSpinner.perform(click());

        DataInteraction appCompatCheckedTextView = onData(anything())
                .inAdapterView(childAtPosition(
                        withClassName(is("android.widget.PopupWindow$PopupBackgroundView")),
                        0))
                .atPosition(position);
        appCompatCheckedTextView.perform(click());
    }

    private static void clickOnSpinnerItem(int position, int spinnerId) {
        ViewInteraction appCompatSpinner = onView(
                allOf(withId(spinnerId)));
        appCompatSpinner.perform(click());

        DataInteraction appCompatCheckedTextView = onData(anything())
                .inAdapterView(childAtPosition(
                        withClassName(is("android.widget.PopupWindow$PopupBackgroundView")),
                        0))
                .atPosition(position);
        appCompatCheckedTextView.perform(click());
    }

    private static Matcher<View> childAtPosition(
            final Matcher<View> parentMatcher, final int position) {

        return new TypeSafeMatcher<View>() {
            @Override
            public void describeTo(Description description) {
                description.appendText("Child at position " + position + " in parent ");
                parentMatcher.describeTo(description);
            }

            @Override
            public boolean matchesSafely(View view) {
                ViewParent parent = view.getParent();
                return parent instanceof ViewGroup && parentMatcher.matches(parent)
                        && view.equals(((ViewGroup) parent).getChildAt(position));
            }
        };
    }

    private static void clickOnFavoriteFragment() {
        ViewInteraction fancyButton4 = onView(
                allOf(withId(R.id.favorite_button),
                        childAtPosition(
                                allOf(
                                        childAtPosition(
                                                withClassName(is("android.widget.RelativeLayout")),
                                                1)),
                                3),
                        isDisplayed()));
        fancyButton4.perform(click());
    }
}
