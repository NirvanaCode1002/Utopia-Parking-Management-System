package com.utopiaparking.services;

import java.util.ArrayList;
import java.util.List;

public class LostAndFound {
    
    public static class LostItem {
        public String description;
        public String locationFound;
        public boolean claimed;

        public LostItem(String description, String locationFound) {
            this.description = description;
            this.locationFound = locationFound;
            this.claimed = false;
        }

        @Override
        public String toString() {
            return description + " (Found at: " + locationFound + ") - " + (claimed ? "CLAIMED" : "UNCLAIMED");
        }
    }

    private List<LostItem> items = new ArrayList<>();

    public void registerItem(String description, String locationFound) {
        items.add(new LostItem(description, locationFound));
    }

    public List<LostItem> getUnclaimedItems() {
        List<LostItem> unclaimed = new ArrayList<>();
        for (LostItem item : items) {
            if (!item.claimed) {
                unclaimed.add(item);
            }
        }
        return unclaimed;
    }

    public boolean claimItem(String description) {
        for (LostItem item : items) {
            if (item.description.equalsIgnoreCase(description) && !item.claimed) {
                item.claimed = true;
                return true; // Claim successful
            }
        }
        return false; // Item not found or already claimed
    }
}
