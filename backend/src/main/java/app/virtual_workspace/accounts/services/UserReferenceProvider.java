package app.virtual_workspace.accounts.services;

import app.virtual_workspace.accounts.models.User;
import app.virtual_workspace.accounts.repositories.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserReferenceProvider {

  private final UserRepository userRepository;

  public UserReferenceProvider(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public User getReference(Long userId) {
    return userRepository.getReferenceById(userId);
  }
}
