package sst.agility.payments;

import lombok.Data;

@Data
public class Participant implements Comparable<Participant> {
    public static final String TAB = "\t";
    private String firstName;
    private String lastName;
    private String club;
    private String email;
    private int friday;
    private int saturday;
    private int sunday;
    private int camping;
    private int frites;
    private int fritesEnfant;
    private int barbecue;
    private int vegan;
    private int children;
    private int thursdayBreakfast;
    private int saturdayBreakfast;
    private int sundayBreakfast;

    private String comments;

    public void increaseFriday() {
        friday++;
    }

    public void increaseSaturday() {
        saturday++;
    }

    public void increaseSunday() {
        sunday++;
    }

    @Override
    public String toString() {
        return firstName + TAB + lastName + TAB + club + TAB + email + TAB + removeZero(friday) + TAB + removeZero(saturday)
                + TAB + removeZero(sunday) + TAB + removeZero(camping) + TAB + removeZero(frites) + TAB + removeZero(fritesEnfant)
                + TAB + removeZero(barbecue) + TAB + removeZero(vegan) + TAB + removeZero(children) + TAB + removeZero(thursdayBreakfast)
                + TAB + removeZero(saturdayBreakfast) + TAB + removeZero(sundayBreakfast) + TAB + correctComments();
    }

    private String correctComments() {
        return comments != null ? comments.replace("\n", " ") : "";
    }

    private String removeZero(int count) {
        return count == 0 ? "" : "" + count;
    }

    @Override
    public int compareTo(Participant o) {
        int compare = this.lastName.compareTo(o.getLastName());
        if (compare == 0) {
            compare = this.firstName.compareTo(o.getFirstName());
        }
        return compare;
    }
}
