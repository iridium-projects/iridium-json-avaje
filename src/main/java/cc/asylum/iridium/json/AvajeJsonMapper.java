package cc.asylum.iridium.json;

import cc.asylum.iridium.core.result.Result;
import cc.asylum.iridium.serialization.Serializable;
import cc.asylum.iridium.serialization.SerializationTarget;
import cc.asylum.iridium.serialization.SerializationType;
import cc.asylum.iridium.serialization.json.JsonMapper;
import io.avaje.jsonb.Jsonb;

public final class AvajeJsonMapper implements JsonMapper {

  private final Jsonb jsonb;

  public AvajeJsonMapper() {
    this(Jsonb.instance());
  }

  public AvajeJsonMapper(final Jsonb jsonb) {
    this.jsonb = jsonb;
  }

  @Override
  public <T> Result<String, Exception> serialize(final SerializationTarget<T> target) {
    if (target.format() != Serializable.Format.JSON) {
      return Result.err(new IllegalArgumentException(
          "AvajeJsonMapper cannot serialize format " + target.format()));
    }

    return Result.of(() -> jsonb.type(target.type()).toJson(target.value()));
  }

  @Override
  public <T> Result<byte[], Exception> serializeBytes(SerializationTarget<T> target) {
    if (target.format() != Serializable.Format.JSON) {
      return Result.err(new IllegalArgumentException(
        "AvajeJsonMapper cannot serialize format " + target.format()));
    }

    return Result.of(() -> jsonb.type(target.type()).toJsonBytes(target.value()));
  }

  @Override
  public <T> Result<SerializationTarget<T>, Exception> deserialize(
      final String content,
      final SerializationType<T> type
  ) {
    if (type.format() != Serializable.Format.JSON) {
      return Result.err(new IllegalArgumentException(
          "AvajeJsonMapper cannot deserialize format " + type.format()));
    }

    return Result.of(() -> type.wrap(jsonb.type(type.type()).fromJson(content)));
  }

  @Override
  public <T> Result<SerializationTarget<T>, Exception> deserializeBytes(byte[] content, SerializationType<T> type) {
    if (type.format() != Serializable.Format.JSON) {
      return Result.err(new IllegalArgumentException(
        "AvajeJsonMapper cannot deserialize format " + type.format()));
    }

    return Result.of(() -> type.wrap(jsonb.type(type.type()).fromJson(content)));
  }
}
