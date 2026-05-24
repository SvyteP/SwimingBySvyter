package com.svyter.spring.swimingbysvyter.serviceImpl;

import com.svyter.spring.swimingbysvyter.dto.ComplexityDTO;
import com.svyter.spring.swimingbysvyter.dto.InventoryDto;
import com.svyter.spring.swimingbysvyter.dto.TrainingsDTO;
import com.svyter.spring.swimingbysvyter.dto.UserListTrainingsGetDTO;
import com.svyter.spring.swimingbysvyter.dto.base.ResponseDTO;
import com.svyter.spring.swimingbysvyter.dto.kafka.QuestionerKafkaDTO;
import com.svyter.spring.swimingbysvyter.dto.kafka.ResponseForMobileKafkaDTO;
import com.svyter.spring.swimingbysvyter.dto.kafka.TrainingsKafkaRequestDTO;
import com.svyter.spring.swimingbysvyter.entity.*;
import com.svyter.spring.swimingbysvyter.exception.NotFoundDataException;
import com.svyter.spring.swimingbysvyter.helpers.RequestStatuses;
import com.svyter.spring.swimingbysvyter.helpers.UserTrainingsUtils;
import com.svyter.spring.swimingbysvyter.kafka.producer.MsgSender;
import com.svyter.spring.swimingbysvyter.repo.CustomersRepo;
import com.svyter.spring.swimingbysvyter.repo.GenerationRequestRepo;
import com.svyter.spring.swimingbysvyter.repo.TrainingsRepo;
import com.svyter.spring.swimingbysvyter.repo.UserTrainingsRepo;
import com.svyter.spring.swimingbysvyter.security.JwtUtils;
import com.svyter.spring.swimingbysvyter.service.UserListTrainingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static com.svyter.spring.swimingbysvyter.helpers.RequestStatuses.*;
import static com.svyter.spring.swimingbysvyter.helpers.UserTrainingsUtils.removeNoCompletedTrainings;

@Service
@RequiredArgsConstructor
public class UserTrainingServiceImpl implements UserListTrainingsService {
    private final UserTrainingsRepo userTrainingsRepo;
    private final CustomersRepo customersRepo;
    private final TrainingsRepo trainingsRepo;
    private final MessageSource messageSource;
    private final JwtUtils jwtUtils;
    private final GenerationRequestRepo generationRequestRepo;
    private final MsgSender<TrainingsKafkaRequestDTO> msgSender;

    @Value("${trainings.request.topic}")
    private String sendTopicName;

    @Override
    public ResponseForMobileKafkaDTO<List<UserListTrainingsGetDTO>> createUserTraining(String token, Boolean isRelevation) {
        Long id = jwtUtils.extractUserId(token);
        Customers customers = customersRepo.findById(id).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.customer.notfound", null, Locale.getDefault()), "id " + id))
        );
        Questioner questioner = customers.getQuestioner();
        List<TrainingsDTO> previousWorkouts = userTrainingsRepo.findAllByCustomers(customers).stream().map(UserTrainings::getTrainings)
                .map(TrainingsDTO::convertToModel)
                .collect(Collectors.toCollection(ArrayList::new));

        GenerationRequest request = generationRequestRepo.findByCustomers(customers).orElseGet(() -> {
            GenerationRequest req = new GenerationRequest(CREATED, customers);
            generationRequestRepo.save(req);
            return req;
        });

        if (request.getState().equals(RequestStatuses.SUCCESSED) && !isRelevation) {
            return new ResponseForMobileKafkaDTO<>(getIsCompletedUserTrainings(token, false).getData(), request.getState());
        }

        request.setState(msgSender.send(sendTopicName,
                new TrainingsKafkaRequestDTO(
                        request.getId(),
                        customers.getId(),
                        new QuestionerKafkaDTO(
                                questioner.getLengthPool(),
                                questioner.getGender(),
                                questioner.getAge(),
                                ComplexityDTO.convertToModel(questioner.getComplexity()),
                                questioner.getTimeTrain(),
                                questioner.getCountTrainOneWeek() * questioner.getCountWeek(),
                                customers.getInventories().stream().map(InventoryDto::convertToModel).collect(Collectors.toList()),
                                previousWorkouts
                        )
                )
        ));
        generationRequestRepo.save(request);

        return new ResponseForMobileKafkaDTO<>(new ArrayList<>(), request.getState());
    }

    /**
     * @deprecated Метод для подбора тренировок из БД, не используется при интеграции с генеративным сервисом
     */
    @Deprecated
    public ResponseDTO<List<UserListTrainingsGetDTO>> oldCreateUserTraining(String token, Boolean isRelevation) {
        Long id = jwtUtils.extractUserId(token);
        Customers customers = customersRepo.findById(id).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.customer.notfound", null, Locale.getDefault()), "id " + id))
        );

        if (isRelevation) {
            if (checkRelevanceTraining(customers.getUserTrainings(), customers)) {
                removeNoCompletedTrainings(customers.getUserTrainings(), userTrainingsRepo);
            }
        }

        if (customers.getUserTrainings().stream().allMatch(UserTrainings::isCompleted)) {
            Questioner questioner = customers.getQuestioner();
            List<Long> inventoriesId = customers.getInventories().stream().map(Inventory::getId).collect(Collectors.toCollection(ArrayList::new));
            List<Trainings> trainings;

            if (!inventoriesId.isEmpty()) {
                trainings = trainingsRepo.findByInventoriesIdAndComplexityIdAndCountInventoriesId(inventoriesId, questioner.getComplexity().getId());
            } else {
                trainings = trainingsRepo.findByComplexityIdAndNullInventoriesId(questioner.getComplexity().getId());
            }
            int allCountTrain = questioner.getCountWeek() * questioner.getCountTrainOneWeek();
            if (trainings.isEmpty()) {
                throw new NotFoundDataException(messageSource.getMessage("error.training.notfound.for.user", null, Locale.getDefault()));
            }

            List<UserTrainings> userTrainings = new ArrayList<>();
            while (allCountTrain > 0) {
                for (Trainings train : trainings) {
                    userTrainings.add(UserTrainingsUtils.createUserTrainings(train, customers, userTrainingsRepo));
                    allCountTrain--;
                    if (allCountTrain == 0) break;
                }
            }


            return new ResponseDTO<>(userTrainings.stream().map(UserListTrainingsGetDTO::convertToModel)
                    .collect(Collectors.toCollection(ArrayList::new)));
        }
        return getIsCompletedUserTrainings(token, false);
    }

    private boolean checkRelevanceTraining(List<UserTrainings> userTrainings, Customers customer) {
        return userTrainings.stream().anyMatch(ut ->
                !ut.getTrainings().getComplexity().getId().equals(customer.getQuestioner().getComplexity().getId())) ||
                userTrainings.stream().anyMatch(ut -> {
                    Set<Long> trainingInventoryIds = ut.getTrainings().getInventories().stream()
                            .map(Inventory::getId)
                            .collect(Collectors.toSet());

                    Set<Long> customerInventoryIds = customer.getInventories().stream()
                            .map(Inventory::getId)
                            .collect(Collectors.toSet());

                    return !trainingInventoryIds.equals(customerInventoryIds);
                });
    }


    @Override
    public ResponseDTO<UserListTrainingsGetDTO> getOneUserTraining(Long userTrainingId) {
        return new ResponseDTO<>(UserListTrainingsGetDTO.convertToModel(userTrainingsRepo.findById(userTrainingId).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.user.training.notfound ", null, Locale.getDefault()), "id " + userTrainingId))
        )));
    }

    // TODO перенести логику в метод
    @Override
    public ResponseDTO<List<UserListTrainingsGetDTO>> getIsCompletedUserTrainings(String token) {
        Long id = jwtUtils.extractUserId(token);
        Customers customers = customersRepo.findById(id).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.customer.notfound", null, Locale.getDefault()), "id " + id))
        );
        return new ResponseDTO<>(userTrainingsRepo.findAllByCustomers(customers).stream()
                .map(UserListTrainingsGetDTO::convertToModel)
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    /* Метод воззвращает список тренировок для пользователя
     *  isCompleted - определяет выполненные/не выполненные
     * */
    @Override
    public ResponseForMobileKafkaDTO<List<UserListTrainingsGetDTO>> getIsCompletedUserTrainings(String token, Boolean isCompleted) {
        Long id = jwtUtils.extractUserId(token);
        Customers customers = customersRepo.findById(id).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.customer.notfound", null, Locale.getDefault()), "id " + id))
        );

        Optional<GenerationRequest> optGenRequest = generationRequestRepo.findByCustomers(customers);

        if (optGenRequest.isEmpty()) {
            return createUserTraining(token, isCompleted);
        }
        GenerationRequest generationRequest = optGenRequest.get();

        return switch (generationRequest.getState()) {
            case CREATED -> createUserTraining(token, isCompleted);
            case ACCEPTED -> new ResponseForMobileKafkaDTO<>(new ArrayList<>(), ACCEPTED);
            case SUCCESSED ->
                    new ResponseForMobileKafkaDTO<>(userTrainingsRepo.findAllByCustomersAndCompleted(customers, isCompleted).stream()
                            .map(UserListTrainingsGetDTO::convertToModel)
                            .collect(Collectors.toCollection(ArrayList::new)), SUCCESSED);
            default -> new ResponseForMobileKafkaDTO<>(new ArrayList<>(), FAILED);
        };
    }

    @Override
    public ResponseDTO<List<UserListTrainingsGetDTO>> getIsLikeUserTrainings(String token, Boolean isLike) {
        Long id = jwtUtils.extractUserId(token);
        Customers customers = customersRepo.findById(id).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.customer.notfound", null, Locale.getDefault()), "id " + id))
        );
        return new ResponseDTO<>(userTrainingsRepo.findAllByCustomersAndLikeTrain(customers, isLike).stream()
                .map(UserListTrainingsGetDTO::convertToModel)
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    @Override
    public ResponseDTO<List<UserListTrainingsGetDTO>> getAllUserTrainings() {
        Iterable<UserTrainings> iterable = userTrainingsRepo.findAll();
        return new ResponseDTO<>(StreamSupport.stream(iterable.spliterator(), false)
                .map(UserListTrainingsGetDTO::convertToModel)
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    @Override
    public void isLikeTraining(Long userTrainingId, boolean isLike) {
        UserTrainings userListTrainings = userTrainingsRepo.findById(userTrainingId).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.user.training.notfound ", null, Locale.getDefault()), "userTrainingId " + userTrainingId))
        );
        userListTrainings.setLikeTrain(isLike);
        userTrainingsRepo.save(userListTrainings);
    }

    @Override
    public void isCompliteTraining(Long userTrainingId, boolean isCompl) {
        UserTrainings userListTrainings = userTrainingsRepo.findById(userTrainingId).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.user.training.notfound ", null, Locale.getDefault()), "userTrainingId " + userTrainingId))
        );
        userListTrainings.setCompleted(isCompl);
        userTrainingsRepo.save(userListTrainings);
    }

    @Override
    public void deleteUserTraining(Long userTrainingId) {
        UserTrainings userTrainings = userTrainingsRepo.findById(userTrainingId).orElseThrow();
        Customers customers = customersRepo.findById(userTrainings.getCustomers().getId()).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.customer.notfound", null, Locale.getDefault()), "id " + userTrainings.getCustomers().getId()))
        );
        Trainings trainings = trainingsRepo.findById(userTrainings.getTrainings().getId()).orElseThrow(
                () -> new NotFoundDataException(String.format(messageSource.getMessage("error.training.notfound ", null, Locale.getDefault()), "id " + userTrainings.getTrainings().getId()))

        );

        customers.getUserTrainings().remove(userTrainings);
        trainings.getUserTrainings().remove(userTrainings);

        customersRepo.save(customers);
        trainingsRepo.save(trainings);
        userTrainingsRepo.deleteById(userTrainingId);
    }

    /*Подумать над типизацией метода и слиянием isLike и isComplete*/
    @Override
    public ResponseDTO<List<TrainingsDTO>> isLikeUserTraining(String token) {
        Long id = jwtUtils.extractUserId(token);
        return new ResponseDTO<>(userTrainingsRepo.findAllByCustomers(customersRepo.findById(id).orElseThrow(
                        () -> new NotFoundDataException(String.format(messageSource.getMessage("error.customer.notfound", null, Locale.getDefault()), "id " + id))
                )).
                stream().filter(UserTrainings::isLikeTrain).map(UserTrainings::getTrainings).map(TrainingsDTO::convertToModel).toList());
    }

    @Override
    public ResponseDTO<List<TrainingsDTO>> isCompletedUserTraining(String token) {
        Long id = jwtUtils.extractUserId(token);
        return new ResponseDTO<>(userTrainingsRepo.findAllByCustomers(customersRepo.findById(id).orElseThrow(
                        () -> new NotFoundDataException(String.format(messageSource.getMessage("error.customer.notfound", null, Locale.getDefault()), "id " + id))
                ))
                .stream().filter(UserTrainings::isCompleted).map(UserTrainings::getTrainings).map(TrainingsDTO::convertToModel).toList());
    }
}
