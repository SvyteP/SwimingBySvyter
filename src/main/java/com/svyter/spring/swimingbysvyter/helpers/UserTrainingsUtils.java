package com.svyter.spring.swimingbysvyter.helpers;

import com.svyter.spring.swimingbysvyter.entity.Customers;
import com.svyter.spring.swimingbysvyter.entity.Trainings;
import com.svyter.spring.swimingbysvyter.entity.UserTrainings;
import com.svyter.spring.swimingbysvyter.repo.UserTrainingsRepo;

import java.util.ArrayList;
import java.util.List;

public class UserTrainingsUtils {

    public static UserTrainings createUserTrainings(Trainings train, Customers customers, UserTrainingsRepo userTrainingsRepo) {
        UserTrainings userTraining = new UserTrainings(train, customers, false, false);
        userTrainingsRepo.save(userTraining);
        return userTraining;
    }

    public static void removeNoCompletedTrainings(List<UserTrainings> userTrainings, UserTrainingsRepo userTrainingsRepo) {
        if (userTrainings == null) return;
        if (userTrainings.isEmpty()) return;

        List<UserTrainings> toDelete = new ArrayList<>();

        for (UserTrainings ut : userTrainings) {
            if (!ut.isCompleted()) {
                toDelete.add(ut);
            }
        }

        userTrainingsRepo.deleteAll(toDelete);

        userTrainings.removeAll(toDelete);
    }

}
