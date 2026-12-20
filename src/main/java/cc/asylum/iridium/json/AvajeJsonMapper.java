package cc.asylum.iridium.json;

import cc.asylum.iridium.core.result.Result;
import cc.asylum.iridium.serialization.Serializable;
import cc.asylum.iridium.serialization.SerializationTarget;
import cc.asylum.iridium.serialization.SerializationType;
import cc.asylum.iridium.serialization.json.JsonMapper;
import io.avaje.jsonb.JsonType;
import io.avaje.jsonb.Jsonb;

import java.util.concurrent.ConcurrentHashMap;

/**
 * {@link JsonMapper} backed by Avaje Jsonb.
 */
public final class AvajeJsonMapper implements JsonMapper {

  private final Jsonb jsonb;
  private final ConcurrentHashMap<Class<?>, JsonType<?>> types = new ConcurrentHashMap<>();

  /**
   * Creates a mapper using the default Jsonb instance.
   */
  public AvajeJsonMapper() {
    this(Jsonb.instance());
  }

  /**
   * Creates a mapper using the given Jsonb instance.
   *
   * @param jsonb the Jsonb instance to delegate to
   */
  public AvajeJsonMapper(final Jsonb jsonb) {
    this.jsonb = jsonb;
  }

  /**
   * Serializes a value to a JSON string.
   *
   * @param target the value and its declared type
   * @return the JSON string, or an error if the format is not JSON
   */
  @Override
  public <T> Result<String, Exception> serialize(final SerializationTarget<T> target) {
    if (target.format() != Serializable.Format.JSON) {
      return Result.err(new IllegalArgumentException(
          "AvajeJsonMapper cannot serialize format " + target.format()));
    }

    return Result.of(() -> jsonb.type(target.type()).toJson(target.value()));
  }

  /**
   * Serializes a value to JSON bytes.
   *
   * @param target the value and its declared type
   * @return the JSON bytes, or an error if the format is not JSON
   */
  @Override
  public <T> Result<byte[], Exception> serializeBytes(SerializationTarget<T> target) {
    if (target.format() != Serializable.Format.JSON) {
      return Result.err(new IllegalArgumentException(
        "AvajeJsonMapper cannot serialize format " + target.format()));
    }

    return Result.of(() -> type(target.type()).toJsonBytes(target.value()));
  }

  @Override
  public Result<String, Exception> serialize(final Object value) {
    try {
      if (value == null) {
        return Result.ok("null");
      }
      return Result.ok(jsonb.toJson(value));
    } catch (final Throwable error) {
      return err(error);
    }
  }

  @Override
  public Result<byte[], Exception> serializeBytes(final Object value) {
    try {
      if (value == null) {
        return Result.ok(type(Object.class).toJsonBytes(null));
      }

      final Class<?> valueClass = value.getClass();
      final JsonType<Object> valueType = jsonb.hasAdapter(valueClass)
          ? typeFor(valueClass)
          : type(Object.class);

      return Result.ok(valueType.toJsonBytes(value));
    } catch (final Throwable error) {
      return err(error);
    }
  }

  /**
   * Deserializes JSON content into a value.
   *
   * @param content the JSON string
   * @param type the target type and format
   * @return the deserialized value, or an error if the format is not JSON
   */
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

  /**
   * Deserializes JSON bytes into a value.
   *
   * @param content the JSON bytes
   * @param type the target type and format
   * @return the deserialized value, or an error if the format is not JSON
   */
  @Override
  public <T> Result<SerializationTarget<T>, Exception> deserializeBytes(byte[] content, SerializationType<T> type) {
    if (type.format() != Serializable.Format.JSON) {
      return Result.err(new IllegalArgumentException(
        "AvajeJsonMapper cannot deserialize format " + type.format()));
    }

    return Result.of(() -> type.wrap(this.type(type.type()).fromJson(content)));
  }

  @Override
  public <T> Result<T, Exception> deserialize(final String content, final Class<T> clazz) {
    try {
      return Result.ok(type(clazz).fromJson(content));
    } catch (final Throwable error) {
      return err(error);
    }
  }

  @Override
  public <T> Result<T, Exception> deserializeBytes(final byte[] content, final Class<T> clazz) {
    try {
      return Result.ok(type(clazz).fromJson(content));
    } catch (final Throwable error) {
      return err(error);
    }
  }

  @SuppressWarnings("unchecked")
  private <T> JsonType<T> type(final Class<T> clazz) {
    return (JsonType<T>) types.computeIfAbsent(clazz, c -> jsonb.type(c));
  }

  @SuppressWarnings("unchecked")
  private <T> JsonType<T> typeFor(final Class<?> clazz) {
    return (JsonType<T>) types.computeIfAbsent(clazz, c -> jsonb.type(c));
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static <T> Result<T, Exception> err(final Throwable error) {
    return (Result) Result.err(error);
  }
}
