package com.ariane.infrastructure.ontology;

import com.ariane.domain.KnowledgeNode;
import com.ariane.domain.port.ISemanticValidator;
import org.apache.jena.ontology.OntModel;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.reasoner.ValidityReport;
import org.apache.jena.util.FileManager;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JenaValidator implements ISemanticValidator {

    private final OntModel baseModel;
    private static final String ONTOLOGY_PATH = "ontology/Fil-Ariane.owl";

    public JenaValidator() {
        this.baseModel = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM_RULE_INF);
        InputStream in = FileManager.get().open(ONTOLOGY_PATH);
        if (in == null) {
            throw new IllegalArgumentException("Ontology file not found: " + ONTOLOGY_PATH);
        }
        baseModel.read(in, null);
    }

    @Override
    public List<String> validate(List<KnowledgeNode> nodes) {
        List<String> errors = new ArrayList<>();

        // 1. Create a temporary model that includes the ontology and extracted data
        OntModel tempModel = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM_RULE_INF, baseModel);
        String namespace = baseModel.getNsPrefixURI("");
        if (namespace == null)
            namespace = "http://com.ariane/ontology/fil-ariane#";
        final String finalNs = namespace;

        // 2. Map KnowledgeNodes to RDF Triples
        for (KnowledgeNode node : nodes) {
            org.apache.jena.ontology.OntClass clazz = tempModel.getOntClass(finalNs + node.concept());
            if (clazz == null) {
                errors.add("Unknown concept: " + node.concept());
                continue;
            }

            org.apache.jena.rdf.model.Resource resource = tempModel.createIndividual(finalNs + node.id(), clazz);

            // Map properties
            if (node.properties() != null) {
                node.properties().forEach((key, value) -> {
                    org.apache.jena.rdf.model.Property prop = tempModel.getProperty(finalNs + key);
                    if (prop != null) {
                        resource.addProperty(prop, value.toString());
                    }
                });
            }

            // Map relationships
            if (node.relationships() != null) {
                for (KnowledgeNode.Relationship rel : node.relationships()) {
                    org.apache.jena.rdf.model.Property relProp = tempModel.getProperty(finalNs + rel.type());
                    if (relProp != null) {
                        resource.addProperty(relProp, tempModel.createResource(finalNs + rel.targetNodeId()));
                    }
                }
            }
        }

        // 3. Perform Reasoning to check consistency
        ValidityReport report = tempModel.validate();

        if (!report.isValid()) {
            for (Iterator<ValidityReport.Report> it = report.getReports(); it.hasNext();) {
                errors.add(it.next().getDescription());
            }
        }

        return errors;
    }
}
