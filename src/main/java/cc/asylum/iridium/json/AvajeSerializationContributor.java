package cc.asylum.iridium.json;

import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.type.AnnotationUseBuilder;
import cc.asylum.iridium.codegen.Processing;
import cc.asylum.iridium.codegen.Service;
import cc.asylum.iridium.codegen.code.Types;
import cc.asylum.iridium.codegen.write.SourceWriter;
import cc.asylum.iridium.serialization.Serializable;
import cc.asylum.iridium.serialization.codegen.SerializationContributor;
import cc.asylum.iridium.serialization.codegen.SerializationTargetModel;
import io.avaje.jsonb.Json;

import java.util.List;
import java.util.Set;

@Service
public final class AvajeSerializationContributor implements SerializationContributor {

  @Override
  public Set<Serializable.Format> formats() {
    return Set.of(Serializable.Format.JSON);
  }

  @Override
  public void contribute(final Processing processing, final SerializationTargetModel target) {
    if (target.type().getAnnotation(Json.class) != null) {
      return;
    }

    final String name = target.type().getSimpleName() + "JsonImport";
    SourceWriter.writeJava(processing.filer(), target.targetPackage(), name, generated -> generated
        .annotation(new AnnotationUseBuilder(TypeRef.of(Json.Import.class))
            .member("value", List.of(Types.of(target.valueType())))
            .build()), target.type());
  }
}
