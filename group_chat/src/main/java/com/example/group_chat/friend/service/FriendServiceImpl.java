package com.example.group_chat.friend.service;

import com.example.group_chat.exception.BadRequestException;
import com.example.group_chat.exception.ResourceNotFoundException;
import com.example.group_chat.friend.dto.FriendDto;
import com.example.group_chat.friend.graph.UserGraphNode;
import com.example.group_chat.friend.repo.UserGraphRepo;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.user.repo.UserRepository;
import com.example.group_chat.util.AppUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService{

    private final UserGraphRepo userGraphRepo;
    private final UserRepository userRepository;
    private final ModelMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<FriendDto> getMyFriends() {
        User user = AppUtils.getCurrentUsr();
        List<UserGraphNode> friendNodes = userGraphRepo.findFriends(user.getId());
        List<Long> friendIds = friendNodes.stream()
                .map(UserGraphNode::getUserId)
                .distinct()
                .toList();
        if (friendIds.isEmpty()){
            return List.of();
        }
        Map<Long, User> usersById =
                userRepository.findAllById(friendIds)
                        .stream()
                        .collect(Collectors.toMap(
                                User::getId,
                                Function.identity()
                        ));

        return friendIds.stream()
                .map(usersById::get)
                .filter(Objects::nonNull)
                .map(friend -> mapper.map(user, FriendDto.class))
                .toList();

    }

    @Override
    @Transactional
    public void unfriend(Long friendId) {
        User user = AppUtils.getCurrentUsr();
        Long currUserId = user.getId();
        if (Objects.equals(currUserId, friendId)) {
            throw new BadRequestException(
                    "You cannot unfriend yourself"
            );
        }
        userRepository.findById(friendId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found: " + friendId
                        )
                );
        if (!userGraphRepo.areFriends(currUserId, friendId)) {
            throw new BadRequestException(
                    "You are not friends with this user"
            );
        }
        userGraphRepo.removeFriendship(currUserId, friendId);

    }
}
