package tmg.flashback.feature.weekend.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import flashback.presentation.localisation.generated.resources.Res
import flashback.presentation.localisation.generated.resources.Res.string
import flashback.presentation.localisation.generated.resources.report_issue_thanks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tmg.flashback.analytics.constants.AnalyticsConstants.analyticsRound
import tmg.flashback.analytics.constants.AnalyticsConstants.analyticsSeason
import tmg.flashback.analytics.manager.AnalyticsManager
import tmg.flashback.data.repo.repository.OverviewRepository
import tmg.flashback.eastereggs.usecases.IsSnowEnabledUseCase
import tmg.flashback.data.repo.repository.RaceRepository
import tmg.flashback.device.usecases.OpenLocationUseCase
import tmg.flashback.device.usecases.OpenWebpageUseCase
import tmg.flashback.feature.weekend.presentation.data.QualifyingSortType
import tmg.flashback.feature.weekend.presentation.data.ResultType
import tmg.flashback.feature.weekend.presentation.data.info.InfoDataMapper
import tmg.flashback.feature.weekend.presentation.data.qualifying.QualifyingDataMapper
import tmg.flashback.feature.weekend.presentation.data.qualifying.sortedBy
import tmg.flashback.feature.weekend.presentation.data.race.RaceDataMapper
import tmg.flashback.feature.weekend.presentation.data.sprint_qualifying.SprintQualifyingDataMapper
import tmg.flashback.feature.weekend.presentation.data.sprint_race.SprintRaceDataMapper
import tmg.flashback.feature.weekend.usecases.GetPreviousRaceUseCase
import tmg.flashback.feature.weekend.utils.getWeekendEventOrder
import tmg.flashback.formula1.model.Location
import tmg.flashback.formula1.model.OverviewRace
import tmg.flashback.formula1.model.QualifyingType
import tmg.flashback.infrastructure.log.logDebug
import tmg.flashback.ui.toasts.ToastManager
import org.koin.core.annotation.KoinViewModel
import tmg.flashback.crashlytics.manager.CrashlyticsManager

@KoinViewModel
class WeekendViewModel(
    private val racesRepository: RaceRepository,
    private val overviewRepository: OverviewRepository,
    private val infoDataMapper: InfoDataMapper,
    private val raceDataMapper: RaceDataMapper,
    private val qualifyingDataMapper: QualifyingDataMapper,
    private val sprintQualifyingDataMapper: SprintQualifyingDataMapper,
    private val sprintRaceDataMapper: SprintRaceDataMapper,
    private val openWebpageUseCase: OpenWebpageUseCase,
    private val openLocationUseCase: OpenLocationUseCase,
    private val getPreviousRaceUseCase: GetPreviousRaceUseCase,
    private val crashlyticsManager: CrashlyticsManager,
    private val toastManager: ToastManager,
    isSnowEnabledUseCase: IsSnowEnabledUseCase,
    coroutineScope: CoroutineScope? = null
): ViewModel() {

    private val scope: CoroutineScope = coroutineScope ?: viewModelScope

    val isSnowEnabled: Boolean = isSnowEnabledUseCase()

    private val seasonRound: MutableStateFlow<Pair<Int, Int>?> = MutableStateFlow(null)

    private val _isLoading: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val resultType: MutableStateFlow<ResultType> = MutableStateFlow(ResultType.DRIVERS)
    private val qualifyingSort: MutableStateFlow<QualifyingSortType> = MutableStateFlow(QualifyingSortType.Qualified)
    private val tab: MutableStateFlow<WeekendTabs> = MutableStateFlow(WeekendTabs.Qualifying)
    private val previousRace: MutableStateFlow<OverviewRace?> = MutableStateFlow(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<WeekendUiState> =
        combine(
            seasonRound
                .filterNotNull()
                .flatMapLatest { (season, round) -> racesRepository.getRace(season, round) },
            qualifyingSort,
            resultType,
            tab,
            previousRace
        ) { race, qualifyingSort, resultType, tab, previousRace ->
            logDebug("WeekendVM", "Calculating WeekendUiState ${race?.raceInfo} - $resultType - $tab")
            if (race == null) {
                return@combine WeekendUiState.NotFound
            }
            _isLoading.update { false }
            val maxLabel = race.qualifying.maxOfOrNull { it.label }
            val qualifyingColumns = listOfNotNull(
                QualifyingType.Q1.takeIf { maxLabel == QualifyingType.Q3 || maxLabel == QualifyingType.Q2 || maxLabel == QualifyingType.Q1 },
                QualifyingType.Q2.takeIf { maxLabel == QualifyingType.Q3 || maxLabel == QualifyingType.Q2 },
                QualifyingType.Q3.takeIf { maxLabel == QualifyingType.Q3 },
            )
            val tabs = getWeekendEventOrder(
                isSprint = race.hasSprint,
                season = race.raceInfo.season
            )
            val selectedTab = if (tabs.contains(tab)) tab else WeekendTabs.Qualifying
            return@combine WeekendUiState.Data(
                season = race.raceInfo.season,
                info = infoDataMapper(race),
                tab = selectedTab,
                tabs = tabs,
                resultType = resultType,
                cancelled = race.raceInfo.cancelled,
                previousRace = previousRace,
                qualifyingResults = qualifyingDataMapper(race)
                    .sortedBy(qualifyingSort),
                qualifyingColumns = qualifyingColumns,
                qualifyingSortOptions = listOfNotNull(
                    QualifyingSortType.Qualified,
                    QualifyingSortType.Q1.takeIf { qualifyingColumns.contains(QualifyingType.Q1) },
                    QualifyingSortType.Q2.takeIf { qualifyingColumns.contains(QualifyingType.Q2) },
                    QualifyingSortType.Q3.takeIf { qualifyingColumns.contains(QualifyingType.Q3) }
                ),
                qualifyingSort = qualifyingSort,
                raceResults = raceDataMapper(race, resultType),
                sprintQualifyingResults = sprintQualifyingDataMapper(race),
                sprintRaceResults = sprintRaceDataMapper(race, resultType)
            )
        }
            .stateIn(scope, SharingStarted.Lazily, WeekendUiState.Initial)

    fun load(season: Int, round: Int, defaultTab: String? = null) {
        this.seasonRound.update {
            season to round
        }
        this.qualifyingSort.update { QualifyingSortType.Qualified }
        this.tab.update { defaultTab?.toWeekendTab(season) ?: WeekendTabs.Qualifying }
        scope.launch {
            val data = racesRepository.getRace(season, round).firstOrNull()
            if (data?.race?.isEmpty() == true && data.qualifying.isEmpty() || data == null) {
                refresh(season)
            }

            val previousRaceOverview = getPreviousRaceUseCase(
                season = season,
                round = round,
            )
            previousRace.update { previousRaceOverview }
        }
    }

    fun sortQualifyingBy(qualifyingSortType: QualifyingSortType) {
        logDebug("Weeekend", "Selecting qualifying type $qualifyingSortType")
        this.qualifyingSort.update { qualifyingSortType }
    }

    fun updateTab(tab: WeekendTabs) {
        logDebug("Weeekend", "Selecting tab $tab")
        this.tab.update { tab }
    }

    fun openLink(link: String) {
        openWebpageUseCase(link)
    }

    fun openMap(location: Location, name: String) {
        openLocationUseCase(
            lat = location.lat,
            lng = location.lng,
            name = name,
        )
    }

    fun reportIssue(season: Int, round: Int, tab: String) {
        scope.launch {
            crashlyticsManager.logException(WeekendDataIncorrectException(
                round = round,
                season = season,
                tab = tab
            ))
            toastManager.showMessage(string.report_issue_thanks)
        }
    }

    fun selectResultType(resultType: ResultType) {
        this.resultType.value = resultType
    }

    private suspend fun refresh(season: Int) {
        _isLoading.update { true }
        racesRepository.populateRaces(season)
        overviewRepository.populateOverview(season)
        _isLoading.update { false }
    }

    fun refresh() {
        scope.launch {
            val (season, _) = seasonRound.value ?: return@launch
            refresh(season)
        }
    }
}

class WeekendDataIncorrectException(
    val round: Int,
    val season: Int,
    val tab: String
): IllegalStateException(
    "Issue reported with $season, round $round ($tab) data"
)