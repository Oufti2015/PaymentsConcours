package sst.agility.payments;

import java.util.ArrayList;
import java.util.List;

public class FirstNameSwap {

    private List<String> list = new ArrayList<>();

    public FirstNameSwap() {
        list.add("Picron Marc");
        list.add("Renard Remy");
        list.add("Durnez Stéphanie");
        list.add("Boubagraouy Leila");
        list.add("De Rycck Françoise");
        list.add("Demarcin Laura");
    }

    public boolean needsToBeSwap(String name) {
        return list.contains(name);
    }
}
