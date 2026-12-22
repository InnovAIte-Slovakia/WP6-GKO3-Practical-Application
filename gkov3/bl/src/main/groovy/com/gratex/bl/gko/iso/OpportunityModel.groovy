package com.gratex.bl.gko.iso

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class OpportunityModel extends EntityModel {

    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Autowired
    EntityRepository opportunityImpactRepository

    @Autowired
    UserInfoRepository userInfoRepository

    @Override
    def init() {
        from ( gkoEnumEntity.model,
                object([
                        owner : string().ref(userInfoRepository),
                        impacts: array(string().ref(opportunityImpactRepository))
                ])
        ).json(false)
    }
}

/*

        // ── PRÍLEŽITOSTI ───────────────────────────────────────────────────────
        [
            code    : 'OPO001',
            name    : 'Rozšírenie portfólia spoločnosti o produkty/technológie/projekty súvisiace s AI a riešením následkov inflačnej a energetickej krízy a s tým spojená expanzia do iných ekonomických sektorov',
            owner   : 'Peter Berky',
            impacts : ['OIMPO001', 'OIMPO009', 'OIMPO010', 'OIMPO011', 'OIMPO013', 'OIMPO014', 'OIMPO015', 'OIMPO016', 'OIMPO028'],
            types   : []
        ],
        [
            code    : 'OPO002',
            name    : 'Zmena na kľúčových pozíciách u existujúcich aj potenciálnych zákazníkov',
            owner   : 'Jozef Kožár',
            impacts : ['OIMPO001', 'OIMPO009', 'OIMPO010'],
        ],
        [
            code    : 'OPO003',
            name    : 'Používaním, hľadaním a vytváraním nových technológií (s dôrazom na AI) podchytiť nových a udržať existujúcich zákazníkov',
            owner   : 'Peter Berky',
            impacts : ['OIMPO001', 'OIMPO003', 'OIMPO017', 'OIMPO019', 'OIMPO020', 'OIMPO021'],
        ],
        [
            code    : 'OPO004',
            name    : 'Zdieľaním informácií a rozširovaním knowledge-base zvýšiť odbornosť, kompetentnosť a angažovanosť zamestnancov (aktuálne hlavne v oblasti AI)',
            owner   : 'Peter Berky',
            impacts : ['OIMPO005', 'OIMPO023', 'OIMPO024'],
        ],
        [
            code    : 'OPO005',
            name    : 'Zvýšenie obchodného potenciálu firmy prehĺbenou spoluprácou so subdodávateľmi, existujúcimi partnermi (v rámci konzorcií) a novými partnermi',
            owner   : 'Jozef Kožár',
            impacts : ['OIMPO001', 'OIMPO008', 'OIMPO016', 'OIMPO025'],
        ],
        [
            code    : 'OPO006',
            name    : 'Pomocou nových vyvíjaných platforiem uspieť u väčšieho počtu menších projektov',
            owner   : 'Jozef Kožár',
            impacts : ['OIMPO001', 'OIMPO015', 'OIMPO016'],
        ],
        [
            code    : 'OPO007',
            name    : 'Získaním certifikátu ISO 37 001 zvýšiť dôveryhodnosť u stávajúcich i potenciálnych partnerov',
            owner   : 'Jozef Kožár',
            impacts : ['OIMPO007', 'OIMPO008', 'OIMPO026', 'OIMPO027'],
        ],
        [
            code    : 'OPO008',
            name    : 'Vstup do nových ekonomických sektorov prostredníctvom využitia existujúcich technologických kompetencií',
            owner   : 'Jozef Kožár',
            impacts : ['OIMPO001', 'OIMPO013', 'OIMPO014', 'OIMPO017'],
        ],
        [
            code    : 'OPO009',
            name    : 'Využitie konzorcií a strategických partnerstiev pri veľkých zákazkách',
            owner   : 'Jozef Kožár',
            impacts : ['OIMPO001', 'OIMPO010', 'OIMPO025'],
        ],
        [
            code    : 'OPO010',
            name    : 'Štandardizáciou riešení a opakovateľných komponentov skrátiť čas dodania projektov',
            owner   : 'Quality Manager',
            impacts : ['OIMPO003', 'OIMPO012', 'OIMPO018'],
        ],
        [
            code    : 'OPO011',
            name    : 'Automatizáciou interných procesov zvýšiť produktivitu a znížiť prevádzkové náklady',
            owner   : 'Peter Berky',
            impacts : ['OIMPO003', 'OIMPO012', 'OIMPO020'],
        ],
        [
            code    : 'OPO012',
            name    : 'Zlepšenie reputácie v oblasti etického a zodpovedného využívania AI',
            owner   : 'Jozef Kožár',
            impacts : ['OIMPO007', 'OIMPO008', 'OIMPO009', 'OIMPO021'],
        ],
        [
            code    : 'OPO013',
            name    : 'Získanie referenčných projektov v oblasti AI pre verejný sektor',
            owner   : 'Jozef Kožár',
            impacts : ['OIMPO001', 'OIMPO009', 'OIMPO027'],
        ],
        [
            code    : 'OPO014',
            name    : 'Rozvoj vlastných produktov alebo poloproduktov (frameworky, knižnice, nástroje)',
            owner   : 'Peter Berky',
            impacts : ['OIMPO001', 'OIMPO015', 'OIMPO016', 'OIMPO028'],
        ],
    ]
}

*/
