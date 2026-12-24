package cc.asylum.iridium.json;

import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.type.AnnotationUseBuilder;
import cc.asylum.iridium.codegen.Processing;
import cc.asylum.iridium.codegen.ServiceProvider;
import cc.asylum.iridium.codegen.code.Types;
import cc.asylum.iridium.codegen.write.SourceWriter;
import cc.asylum.iridium.serialization.Serializable;
import cc.asylum.iridium.serialization.codegen.SerializationContributor;
import cc.asylum.iridium.serialization.codegen.SerializationTargetModel;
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
