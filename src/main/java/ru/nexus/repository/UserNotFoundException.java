package ru.nexus.repository;

public class UserNotFoundException extends RuntimeException {
  public UserNotFoundException() {
    super("Пользователь не найден");
  }
}
