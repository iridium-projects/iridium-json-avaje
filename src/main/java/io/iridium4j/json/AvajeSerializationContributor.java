package io.iridium4j.json;

import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.type.AnnotationUseBuilder;
import io.iridium4j.codegen.Processing;
import io.iridium4j.codegen.ServiceProvider;
import io.iridium4j.codegen.code.Types;
import io.iridium4j.codegen.write.SourceWriter;
import io.iridium4j.serialization.Serializable;
import io.iridium4j.serialization.codegen.SerializationContributor;
import io.iridium4j.serialization.codegen.SerializationTargetModel;
import io.avaje.jsonb.Json;

import java.util.List;
import java.util.Set;

/**
 * {@link SerializationContributor} that adds Avaje {@code @Json.Import}
 * annotations for JSON-serializable types.
 */
@ServiceProvider
public final class AvajeSerializationContributor implements SerializationContributor {

  /**
   * Returns the serialization formats supported by this contributor.
   *
   * @return the singleton set containing {@link Serializable.Format#JSON}
   */
  @Override
  public Set<Serializable.Format> formats() {
    return Set.of(Serializable.Format.JSON);
  }

  /**
   * Adds an Avaje JSON import annotation unless the type already declares one.
   *
   * @param processing the annotation processing context
   * @param target the serialization target model to augment
   */
  @Override
  public void contribute(final Processing processing, final SerializationTargetModel target) {
    if (target.type().getAnnotation(Json.class) != null) {
      return;
    }

    final String name = target.type().getSimpleName() + "JsonImport";
    SourceWriter.writeJava(processing.filer(), target.targetPackage(), name, "iridium-json-avaje", generated -> generated
        .annotation(new AnnotationUseBuilder(TypeRef.of(Json.Import.class))
            .member("value", List.of(Types.of(target.valueType())))
            .build()), target.type());
  }
}
