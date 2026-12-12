package ru.nexus.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.nexus.dto.*;
import ru.nexus.service.GalleryService;
import ru.nexus.service.ProfileService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PhotoController {
  private final GalleryService gallery;
  private final ProfileService profiles;

  @PostMapping(value = "/profiles/me/avatar", consumes = "multipart/form-data")
  public Object uploadAvatar(
    @AuthenticationPrincipal Long viewer,
    @RequestParam("file") MultipartFile file
  ) {
    return profiles.uploadAvatar(viewer, file);
  }

  @DeleteMapping("/profiles/me/avatar")
  public Object removeAvatar(
    @AuthenticationPrincipal Long viewer
  ) {
    return profiles.removeAvatar(viewer);
  }

  @GetMapping(value = "/avatars/{id}")
  public ResponseEntity<byte[]> avatar(
    @PathVariable Long id,
    @RequestParam(required = false) String access
  ) {
    return image(gallery.firstId(id), access);
  }

  @GetMapping("/photos/{id}")
  public ResponseEntity<byte[]> image(
    @PathVariable Long id,
    @RequestParam(required = false) String access
  ) {
    var image = gallery.image(id, access);
    return ResponseEntity.ok()
      .header("Content-Type", image.type())
      .header("Cache-Control", "private, no-store")
      .header("X-Content-Type-Options", "nosniff")
      .body(image.bytes());
  }

  @PostMapping(value = "/profiles/me/photos", consumes = "multipart/form-data")
  public Object addPhoto(
    @AuthenticationPrincipal Long viewer,
    @RequestParam("file") MultipartFile file
  ) {
    gallery.add(viewer, file);
    return profiles.profileFor(viewer, viewer);
  }

  @PutMapping(
    value = "/profiles/me/photos/{photoId}",
    consumes = "multipart/form-data"
  )
  public Object replacePhoto(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long photoId,
    @RequestParam("file") MultipartFile file
  ) {
    gallery.replace(viewer, photoId, file);
    return profiles.profileFor(viewer, viewer);
  }

  @DeleteMapping("/profiles/me/photos/{photoId}")
  public Object deletePhoto(
    @AuthenticationPrincipal Long viewer,
    @PathVariable Long photoId
  ) {
    gallery.delete(viewer, photoId);
    return profiles.profileFor(viewer, viewer);
  }

  @PutMapping("/profiles/me/photos/order")
  public Object orderPhotos(
    @AuthenticationPrincipal Long viewer,
    @Valid @RequestBody PhotoOrder order
  ) {
    gallery.reorder(viewer, order.ids());
    return profiles.profileFor(viewer, viewer);
  }
}
