package strategy;

import model.FileSystemNode;

public interface OrganizationStrategy {
    String resolveCategory(FileSystemNode node);
}
