package sopt.org.homepage.project.mapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;
import sopt.org.homepage.infrastructure.external.playground.dto.PlaygroundProjectDetailResponse;
import sopt.org.homepage.infrastructure.external.playground.dto.PlaygroundProjectResponseDto;
import sopt.org.homepage.infrastructure.external.playground.dto.Role;
import sopt.org.homepage.project.dto.record.Category;
import sopt.org.homepage.project.dto.record.Link;
import sopt.org.homepage.project.dto.record.Member;
import sopt.org.homepage.project.dto.response.ProjectDetailResponseDto;
import sopt.org.homepage.project.dto.response.ProjectsResponseDto;
import sopt.org.homepage.project.dto.type.LinkType;
import sopt.org.homepage.project.dto.type.PlatformType;
import sopt.org.homepage.project.dto.type.ServiceType;


@Component
public class ProjectResponseMapper {

    public ProjectsResponseDto toProjectResponse(PlaygroundProjectResponseDto project) {
        List<Link> links = project.links() != null ?
                project.links().stream()
                        .map(link -> new Link(LinkType.fromValue(link.linkTitle()), link.linkUrl()))
                        .toList() :
                Collections.emptyList();

        Category category = new Category(project.category());

        return ProjectsResponseDto.builder()
                .id(project.id())
                .name(project.name())
                .generation(project.generation())
                .category(category)
                .serviceType(project.serviceType())
                .summary(project.summary())
                .detail(project.detail())
                .logoImage(project.logoImage())
                .thumbnailImage(project.thumbnailImage())
                .isAvailable(project.isAvailable())
                .isFounding(project.isFounding())
                .links(links)
                .build();
    }

    public ProjectDetailResponseDto toProjectDetailResponse(PlaygroundProjectDetailResponse project) {
        List<Link> links = project.links() != null ?
                project.links().stream()
                        .map(link -> new Link(LinkType.fromValue(link.linkTitle()), link.linkUrl()))
                        .toList() :
                Collections.emptyList();

        Category category = new Category(project.category());
        List<Member> members = project.members().stream()
                .map(member -> new Member(
                        member.memberName(),
                        Role.fromValue(member.memberRole()),
                        member.memberDescription()
                ))
                .toList();
        List<String> projectImages = project.images() != null ? project.images() : List.of();
        String projectImage = projectImages.isEmpty() ? null : projectImages.get(0);
        List<PlatformType> platformTypes = resolvePlatformTypes(project.serviceType(), members, links);

        return ProjectDetailResponseDto.builder()
                .id(project.id())
                .name(project.name())
                .generation(project.generation())
                .category(category)
                .projectImage(projectImage)
                .projectImages(projectImages)
                .serviceType(project.serviceType())
                .platformTypes(platformTypes)
                .summary(project.summary())
                .detail(project.detail())
                .logoImage(project.logoImage())
                .thumbnailImage(project.thumbnailImage())
                .isAvailable(project.isAvailable())
                .isFounding(project.isFounding())
                .links(links)
                .startAt(project.startAt())
                .endAt(project.endAt())
                .uploadedAt(project.createdAt())
                .updatedAt(project.updatedAt())
                .members(members)
                .build();
    }

    private List<PlatformType> resolvePlatformTypes(
            List<ServiceType> serviceTypes, List<Member> members, List<Link> links) {
        if (serviceTypes == null || !serviceTypes.contains(ServiceType.APP)) {
            return List.of();
        }

        List<Role> roles = members.stream().map(Member::role).toList();
        List<LinkType> linkTypes = links.stream()
                .filter(link -> link.url() != null && !link.url().isBlank())
                .map(Link::title)
                .toList();
        List<PlatformType> platformTypes = new ArrayList<>(2);
        if (roles.contains(Role.ANDROID) || linkTypes.contains(LinkType.GOOGLE_PLAYSTORE)) {
            platformTypes.add(PlatformType.ANDROID);
        }
        if (roles.contains(Role.IOS) || linkTypes.contains(LinkType.APP_STORE)) {
            platformTypes.add(PlatformType.IOS);
        }
        return platformTypes;
    }

}
