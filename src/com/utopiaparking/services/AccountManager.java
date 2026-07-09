package com.utopiaparking.services;

import com.utopiaparking.core.UserAccount;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AccountManager {
    
    // Simulating a database using Java Collections Maps
    private Map<String, UserAccount> memberDatabase = new HashMap<>();

    public String registerMember(String fullName, String phoneNumber, String licensePlate) {
        // Generate a random 5 digit member ID
        String memberId = "MEM-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        
        UserAccount newAccount = new UserAccount(memberId, fullName, phoneNumber, licensePlate);
        memberDatabase.put(memberId, newAccount);
        
        return memberId;
    }

    public UserAccount getMember(String memberId) {
        return memberDatabase.get(memberId); // Returns null if not found
    }
    
    public boolean isMember(String memberId) {
        return memberDatabase.containsKey(memberId);
    }
}
