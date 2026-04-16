package org.example.bulletin_board_backend.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.example.bulletin_board_backend.dto.request.AdvertisementSearchRequest;
import org.example.bulletin_board_backend.dto.request.attribute.AttributeFilterRequest;
import org.example.bulletin_board_backend.dto.response.advertisement.ListingAdvertisementDto;
import org.example.bulletin_board_backend.dto.response.attribute.AttributeValueResponse;
import org.example.bulletin_board_backend.dto.response.attribute.SimpleAttributeValueResponse;
import org.example.bulletin_board_backend.dto.response.util.MetaResponseDto;
import org.example.bulletin_board_backend.dto.response.util.PagedResponseDto;
import org.example.bulletin_board_backend.entity.AdAttributeValueEntity;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.example.bulletin_board_backend.entity.AdvertisementEntity_;
import org.example.bulletin_board_backend.entity.AttributeSchemaEntity;
import org.example.bulletin_board_backend.entity.attribute.schema.AttributeType;
import org.example.bulletin_board_backend.mapper.AdvertisementMapper;
import org.example.bulletin_board_backend.mapper.AttributeMapper;
import org.example.bulletin_board_backend.repository.AdvertisementRepository;
import org.example.bulletin_board_backend.repository.AttributeRepository;
import org.example.bulletin_board_backend.service.utility.FilterAttributeValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvertisementSearchService {

    private final EntityManager entityManager;
    private final FilterAttributeValidator filterValidator;

    private final AttributeRepository attributeSchemaRepository;
    private final AdvertisementRepository advertisementRepository;

    private final AttributesValueService attributesValueService;
    private final AdvertisementMapper advertisementMapper;
    private final AttributeMapper attributeMapper;


    @Transactional

    //TODO унифифировать получение атрибутов характеристик
    public PagedResponseDto<ListingAdvertisementDto> searchAdvertisement(
            AdvertisementSearchRequest advertisementSearchRequest
    )  {
        Page<Long> pageAdIds = search(advertisementSearchRequest);

        List<Long> ids = pageAdIds.getContent();

        List<AdvertisementEntity> ads = advertisementRepository.findAllById(ids);

        Map<Long, AdvertisementEntity> adMap = ads.stream()
                .collect(Collectors.toMap(AdvertisementEntity::getId, Function.identity()));

        List<ListingAdvertisementDto> list = ids.stream()
                .map(id -> {
                    AdvertisementEntity entity = adMap.get(id);

                    if (entity == null) {
                        throw new RuntimeException("Ad not found: " + id);
                    }

                    ListingAdvertisementDto dto = advertisementMapper.toListingDto(entity);
                    dto.setAttributes(getTopFiveAttributes(id)); //TODO N+1 тут

                    return dto;
                })
                .toList();

        var meta = MetaResponseDto.builder()
                .total(pageAdIds.getTotalElements())
                .offest((long) pageAdIds.getNumber())
                .limit((long) pageAdIds.getSize())
                .build();

        return new <ListingAdvertisementDto>PagedResponseDto(list,meta);

    }

    //TODO заменить
    public List<SimpleAttributeValueResponse> getTopFiveAttributes(Long adId) {
        return Optional.ofNullable(attributesValueService.getAttributeValueByAdvertisementId(adId))
                .orElseGet(Collections::emptyList).stream()
                .sorted(Comparator.comparing(AttributeValueResponse::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(5)
                .map(attributeMapper::toSimpleResponse)
                .toList();
    }
    public Page<Long> search(
            AdvertisementSearchRequest request
    ) {

        log.info("Start search for parameters: {}", request);
        List<AttributeFilterRequest> filters = normalizeFilters(request);
        log.info("Normilize PASSED");

        // 1. Валидация
        //TODO заменить это убожество
        try{
            filterValidator.validateAll(filters);
        }catch (BadRequestException e){
            throw new RuntimeException(e);
        }

        log.info("Validate PASSED");

        // 2. Подгружаем схемы атрибутов

        //TODO заменить это убожество
        Map<Long, AttributeSchemaEntity> schemaMap;
        try{
           schemaMap = loadSchemas(filters);
        }catch (BadRequestException e){
            throw new RuntimeException(e);
        }
        log.info("Attribute Schemas PASSED");
        // 3. Основной запрос
        List<Long> contentIds = executeQueryIds(request, filters, schemaMap);
        log.info("executeQuery Criteria PASSED");
        // 4. Count-запрос
        long total = executeCountQuery(request, filters, schemaMap);
        var page = new PageImpl<>(
                contentIds,
                PageRequest.of(request.getPage(), request.getSize()),
                total
        );
        return page;
    }

    // ------------------------------------------------------------
    // NORMALIZATION
    // ------------------------------------------------------------

    private List<AttributeFilterRequest> normalizeFilters(
            AdvertisementSearchRequest request
    ) {
        return request.getFilters() == null ? List.of() : request.getFilters();
    }

    // ------------------------------------------------------------
    // SCHEMA LOADING
    // ------------------------------------------------------------

    private Map<Long, AttributeSchemaEntity> loadSchemas(
            List<AttributeFilterRequest> filters
    ) throws BadRequestException {

        if (filters.isEmpty()) return Map.of();

        Set<Long> ids = filters.stream()
                .map(AttributeFilterRequest::getAttributeId)
                .collect(Collectors.toSet());

        List<AttributeSchemaEntity> schemas = attributeSchemaRepository.findAllById(ids);

        if (schemas.size() != ids.size()) {
            throw new BadRequestException("Некоторые атрибуты не существуют");
        }

        return schemas.stream()
                .collect(Collectors.toMap(AttributeSchemaEntity::getId, s -> s));
    }

    // ------------------------------------------------------------
    // MAIN QUERY
    // ------------------------------------------------------------

    private List<AdvertisementEntity> executeQuery(
            AdvertisementSearchRequest request,
            List<AttributeFilterRequest> filters,//на этом этапе уже должно все быть гуд
            Map<Long, AttributeSchemaEntity> schemaMap
    ) {
        //Criteria builder
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        //второй параметр в hql createQuery("",*.class)
        //criteria а не сам query
        CriteriaQuery<AdvertisementEntity> cq = criteriaBuilder.createQuery(AdvertisementEntity.class);//то что хотим возвращать

        //сопоставимо с "select u from User u"
        //откуда начнем запрос (Root)
        Root<AdvertisementEntity> root = cq.from(AdvertisementEntity.class);

        List<Predicate> predicates = buildPredicates(request, criteriaBuilder, root, filters, schemaMap);

        //select(root) --> root.get("id")
        // т.к возникает ошибка с Proxy да и AttributeValue нам надо склепать отдельно
        cq.select(root)//
                .where(criteriaBuilder.and(predicates.toArray(new Predicate[0])))
                .distinct(true);//уникальные но мб и не надо

        log.info("predicates for Criteria PASSED");
        TypedQuery<AdvertisementEntity> query = entityManager.createQuery(cq);


        applyPagination(request, query);

        return query.getResultList();
    }
    private List<Long> executeQueryIds(
            AdvertisementSearchRequest request,
            List<AttributeFilterRequest> filters,
            Map<Long, AttributeSchemaEntity> schemaMap
    ) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        // Теперь Query возвращает Long
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<AdvertisementEntity> root = cq.from(AdvertisementEntity.class);

        List<Predicate> predicates = buildPredicates(request, cb, root, filters, schemaMap);

        // Выбираем только ID
        cq.select(root.get("id"))
                .where(cb.and(predicates.toArray(new Predicate[0])))
                .distinct(true);

        TypedQuery<Long> query = entityManager.createQuery(cq);
        applyPagination(request, query);

        return query.getResultList();
    }

    // ------------------------------------------------------------
    // COUNT QUERY
    // ------------------------------------------------------------

    private long executeCountQuery(
            AdvertisementSearchRequest request,
            List<AttributeFilterRequest> filters,
            Map<Long, AttributeSchemaEntity> schemaMap
    ) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);

        Root<AdvertisementEntity> root = cq.from(AdvertisementEntity.class);

        List<Predicate> predicates = buildPredicates(request, cb, root, filters, schemaMap);

        cq.select(cb.countDistinct(root))
                .where(cb.and(predicates.toArray(new Predicate[0])));

        return entityManager.createQuery(cq).getSingleResult();
    }

    // ------------------------------------------------------------
    // COMMON PREDICATE BUILDER
    // ------------------------------------------------------------

    private List<Predicate> buildPredicates(
            AdvertisementSearchRequest request,
            CriteriaBuilder criteriaBuilder,
            Root<AdvertisementEntity> root,
            List<AttributeFilterRequest> filters,
            Map<Long, AttributeSchemaEntity> schemaMap
    ) {
        List<Predicate> predicates = new ArrayList<>();

        //Свежее что сырое

        //3 нижних IF это для базового поиска
        //цена и имя объявления это характеристики ОБЪЯВЛЕНИЯ а не ТОВАРА
        //важно отличать это

        //Поиск по названию (без учета регистра)
        if (request.getQuery() != null && !request.getQuery().isBlank()) {
            String searchText = "%" + request.getQuery().toLowerCase() + "%";
            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), searchText));
        }

        //Фильтр по минимальной цене
        if (request.getMinPrice() != null) {
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), request.getMinPrice()));
        }

        //Фильтр по максимальной цене
        if (request.getMaxPrice() != null) {
            predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), request.getMaxPrice()));
        }

        // базовые условия
        //так то по хороше дропнуть это условие
        //TODO проверка на существование categoryId
        //TODO проверить что все attributeID которые прислали есть в categoryId
        //TODO заранее проверить categoryId IN Advertisement (нет)

        if (request.getCategoryId() != null) {
            predicates.add(
                    //equal(поле откуда берем,с чем сравниваем)
                    criteriaBuilder.equal(//Advertisement
                            root.get(AdvertisementEntity_.CATEGORY).get("id"), request.getCategoryId())
            );
        }

        // фильтры по атрибутам через EXISTS
        for (AttributeFilterRequest filter : filters) {
            predicates.add(buildAttributeExistsPredicate(criteriaBuilder, root, filter, schemaMap));
        }

        return predicates;
    }

    // ------------------------------------------------------------
    // EXISTS FOR ATTRIBUTE
    // ------------------------------------------------------------

    private Predicate buildAttributeExistsPredicate(
            CriteriaBuilder criteriaBuilder,//на основе Advertisement
            Root<AdvertisementEntity> root,//на основе Advertisement
            AttributeFilterRequest filter,
            Map<Long, AttributeSchemaEntity> schemaMap
    ) {
        //Внутри основного запроса будет еще один маленький, вложенный запрос
        Subquery<Long> sub = criteriaBuilder.createQuery().subquery(Long.class);

        //точку начала это таблица AdAttributeValueEntity
        Root<AdAttributeValueEntity> subRoot = sub.from(AdAttributeValueEntity.class);

        Predicate base = criteriaBuilder.and(
                criteriaBuilder.equal(subRoot.get("advertisement"), root),
                criteriaBuilder.equal(subRoot.get("attributeSchema").get("id"), filter.getAttributeId())
        );

        AttributeType type = schemaMap.get(filter.getAttributeId()).getAttributeType();

        //для каждого типа характеристики свой Predicate IN  =><= Like
        Predicate valuePredicate = buildValuePredicate(criteriaBuilder, subRoot, filter, type);

        sub.select(criteriaBuilder.literal(1L))
                .where(criteriaBuilder.and(base, valuePredicate));

        return criteriaBuilder.exists(sub);
    }

    // ------------------------------------------------------------
    // VALUE PREDICATE
    // ------------------------------------------------------------

    private Predicate buildValuePredicate(
            CriteriaBuilder cb,
            Root<AdAttributeValueEntity> root,
            AttributeFilterRequest filter,
            AttributeType type
    ) {
        return switch (type) {

            case REFERENCE, SELECT ->
                    root.get("dictionaryEntry").get("id").in(filter.getDictionaryIds());

            case RANGE -> {
                List<Predicate> ps = new ArrayList<>();

                if (filter.getFrom() != null) {
                    ps.add(cb.greaterThanOrEqualTo(
                            root.get("numberValue"),
                            BigDecimal.valueOf(filter.getFrom())
                    ));
                }

                if (filter.getTo() != null) {
                    ps.add(cb.lessThanOrEqualTo(
                            root.get("numberValue"),
                            BigDecimal.valueOf(filter.getTo())
                    ));
                }

                yield cb.and(ps.toArray(new Predicate[0]));
            }

            case TEXT ->
                    cb.like(
                            cb.lower(root.get("rawValue")),
                            "%" + filter.getText().toLowerCase() + "%"
                    );

            default -> throw new IllegalStateException("Unsupported type: " + type);
        };
    }

    // ------------------------------------------------------------
    // PAGINATION
    // ------------------------------------------------------------

    private void applyPagination(AdvertisementSearchRequest request, TypedQuery<?> query) {
        query.setFirstResult(request.getPage() * request.getSize());
        query.setMaxResults(request.getSize());
    }
}