package com.nekonaru.pedeef.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/** Every user-facing string, English first then Bahasa Indonesia below. */
@Immutable
class Strings(private val map: Map<String, String>) {
  val back: String get() = map["back"]!!
  val save: String get() = map["save"]!!
  val share: String get() = map["share"]!!
  val open: String get() = map["open"]!!
  val delete: String get() = map["delete"]!!
  val rename: String get() = map["rename"]!!
  val cancel: String get() = map["cancel"]!!
  val done: String get() = map["done"]!!
  val ok: String get() = map["ok"]!!
  val search: String get() = map["search"]!!
  val apply: String get() = map["apply"]!!
  val homeTagline: String get() = map["homeTagline"]!!
  val pinned: String get() = map["pinned"]!!
  val allTools: String get() = map["allTools"]!!
  val searchHint: String get() = map["searchHint"]!!
  val noMatches: String get() = map["noMatches"]!!
  val pin: String get() = map["pin"]!!
  val unpin: String get() = map["unpin"]!!
  val scan: String get() = map["scan"]!!
  val files: String get() = map["files"]!!
  val settings: String get() = map["settings"]!!
  val onboardingTitle: String get() = map["onboardingTitle"]!!
  val onboardingBody: String get() = map["onboardingBody"]!!
  val onboardingStart: String get() = map["onboardingStart"]!!
  val recentFiles: String get() = map["recentFiles"]!!
  val secCapture: String get() = map["secCapture"]!!
  val secCombineSplit: String get() = map["secCombineSplit"]!!
  val secArrange: String get() = map["secArrange"]!!
  val secFillMarkup: String get() = map["secFillMarkup"]!!
  val secProtectShrink: String get() = map["secProtectShrink"]!!
  val secAutomate: String get() = map["secAutomate"]!!
  val secNew: String get() = map["secNew"]!!
  val preview: String get() = map["preview"]!!
  val resultReady: String get() = map["resultReady"]!!
  val pickFiles: String get() = map["pickFiles"]!!
  val pickImages: String get() = map["pickImages"]!!
  val runBusy: String get() = map["runBusy"]!!
  val savedTo: String get() = map["savedTo"]!!
  val shareFile: String get() = map["shareFile"]!!
  val tryAgain: String get() = map["tryAgain"]!!
  val passwordPrompt: String get() = map["passwordPrompt"]!!
  val passwordWrong: String get() = map["passwordWrong"]!!
  val unlock: String get() = map["unlock"]!!
  val batch: String get() = map["batch"]!!
  val openResult: String get() = map["openResult"]!!
  val viewerSearchHint: String get() = map["viewerSearchHint"]!!
  val copyPageText: String get() = map["copyPageText"]!!
  val pageTextCopied: String get() = map["pageTextCopied"]!!
  val pageOf: String get() = map["pageOf"]!!
  val openElsewhere: String get() = map["openElsewhere"]!!
  val textNotFound: String get() = map["textNotFound"]!!
  val searchResults: String get() = map["searchResults"]!!
  val prevMatch: String get() = map["prevMatch"]!!
  val nextMatch: String get() = map["nextMatch"]!!
  val filesTitle: String get() = map["filesTitle"]!!
  val filesEmpty: String get() = map["filesEmpty"]!!
  val newFolder: String get() = map["newFolder"]!!
  val folderName: String get() = map["folderName"]!!
  val moveTo: String get() = map["moveTo"]!!
  val exportTo: String get() = map["exportTo"]!!
  val settingsTitle: String get() = map["settingsTitle"]!!
  val appearance: String get() = map["appearance"]!!
  val themeSystem: String get() = map["themeSystem"]!!
  val themeLight: String get() = map["themeLight"]!!
  val themeDark: String get() = map["themeDark"]!!
  val scheme: String get() = map["scheme"]!!
  val schemeEmber: String get() = map["schemeEmber"]!!
  val schemeCherry: String get() = map["schemeCherry"]!!
  val schemeArctic: String get() = map["schemeArctic"]!!
  val dynamicColor: String get() = map["dynamicColor"]!!
  val dynamicColorHint: String get() = map["dynamicColorHint"]!!
  val nightMode: String get() = map["nightMode"]!!
  val nightModeHint: String get() = map["nightModeHint"]!!
  val language: String get() = map["language"]!!
  val about: String get() = map["about"]!!
  val versionLabel: String get() = map["versionLabel"]!!
  val privacyPolicy: String get() = map["privacyPolicy"]!!
  val openSource: String get() = map["openSource"]!!
  val clearAppData: String get() = map["clearAppData"]!!
  val clearAppDataConfirm: String get() = map["clearAppDataConfirm"]!!
  val appDataCleared: String get() = map["appDataCleared"]!!
  val clearCache: String get() = map["clearCache"]!!
  val cacheSize: String get() = map["cacheSize"]!!
  val cacheCleared: String get() = map["cacheCleared"]!!
  val scanFailed: String get() = map["scanFailed"]!!
  val playServicesMissing: String get() = map["playServicesMissing"]!!
  val importImages: String get() = map["importImages"]!!
  val makeSearchable: String get() = map["makeSearchable"]!!
  val scanFilterColor: String get() = map["scanFilterColor"]!!
  val scanFilterGray: String get() = map["scanFilterGray"]!!
  val scanFilterBw: String get() = map["scanFilterBw"]!!
  val scanFilterWhiteboard: String get() = map["scanFilterWhiteboard"]!!
  val scanSave: String get() = map["scanSave"]!!
  val scanEmpty: String get() = map["scanEmpty"]!!
  val buildingPdf: String get() = map["buildingPdf"]!!
  val ocrInProgress: String get() = map["ocrInProgress"]!!
  val genericError: String get() = map["genericError"]!!
  val cannotOpenPdf: String get() = map["cannotOpenPdf"]!!
  val fileTooLarge: String get() = map["fileTooLarge"]!!
  val storageAccessTitle: String get() = map["storageAccessTitle"]!!
  val storageAccessBody: String get() = map["storageAccessBody"]!!
  val storageAccessButton: String get() = map["storageAccessButton"]!!
  val storageAccessHint: String get() = map["storageAccessHint"]!!
  val storageAccessDenied: String get() = map["storageAccessDenied"]!!
  val savedToDownload: String get() = map["savedToDownload"]!!
  val savedToApp: String get() = map["savedToApp"]!!
  val saveToFiles: String get() = map["saveToFiles"]!!
  val bookmarks: String get() = map["bookmarks"]!!
  val print: String get() = map["print"]!!
  val sortName: String get() = map["sortName"]!!
  val sortDate: String get() = map["sortDate"]!!
  val sortSize: String get() = map["sortSize"]!!
  val sortExt: String get() = map["sortExt"]!!
  val rotateAll: String get() = map["rotateAll"]!!
  val savedNFiles: String get() = map["savedNFiles"]!!
  val decryptNotice: String get() = map["decryptNotice"]!!
  val versionRow: String get() = map["versionRow"]!!
  val checkingUpdates: String get() = map["checkingUpdates"]!!
  val upToDate: String get() = map["upToDate"]!!
  val updateAvailable: String get() = map["updateAvailable"]!!
  val checkFailed: String get() = map["checkFailed"]!!
  val sponsor: String get() = map["sponsor"]!!
  val sponsorBody: String get() = map["sponsorBody"]!!
  val developer: String get() = map["developer"]!!
  val viewOnGithub: String get() = map["viewOnGithub"]!!
  val pageThumbs: String get() = map["pageThumbs"]!!
  val fileOne: String get() = map["fileOne"]!!
  val fileMany: String get() = map["fileMany"]!!
  val searchInFolder: String get() = map["searchInFolder"]!!
  val reset: String get() = map["reset"]!!
  val color: String get() = map["color"]!!
  val pageName: String get() = map["pageName"]!!
  val speakPage: String get() = map["speakPage"]!!
  val stopSpeech: String get() = map["stopSpeech"]!!
  val savePreset: String get() = map["savePreset"]!!
  val loadPreset: String get() = map["loadPreset"]!!
  val presets: String get() = map["presets"]!!
  val batchRun: String get() = map["batchRun"]!!
  val batchSelect: String get() = map["batchSelect"]!!
  val batchProgress: String get() = map["batchProgress"]!!
  val batchDone: String get() = map["batchDone"]!!
  val star: String get() = map["star"]!!
  val unstar: String get() = map["unstar"]!!
  val selected: String get() = map["selected"]!!
  val selectAll: String get() = map["selectAll"]!!
  val quickActions: String get() = map["quickActions"]!!
  val searchHistory: String get() = map["searchHistory"]!!
  val clearHistory: String get() = map["clearHistory"]!!
  val spread: String get() = map["spread"]!!
  val thumbnails: String get() = map["thumbnails"]!!
  val more: String get() = map["more"]!!
  val clearSearch: String get() = map["clearSearch"]!!
  val offlineBadge: String get() = map["offlineBadge"]!!
  val scanReady: String get() = map["scanReady"]!!
  val scanProcessing: String get() = map["scanProcessing"]!!
  val keepControls: String get() = map["keepControls"]!!
  val progressPage: String get() = map["progressPage"]!!
  val pagePair: String get() = map["pagePair"]!!
  val hideThumbs: String get() = map["hideThumbs"]!!
  val positionHint: String get() = map["positionHint"]!!
  val workflows: String get() = map["workflows"]!!
  val saveWorkflow: String get() = map["saveWorkflow"]!!
  val loadWorkflow: String get() = map["loadWorkflow"]!!
  val importJson: String get() = map["importJson"]!!
  val exportJson: String get() = map["exportJson"]!!
  val deleteWorkflow: String get() = map["deleteWorkflow"]!!
  val history: String get() = map["history"]!!
  val clearHistoryAll: String get() = map["clearHistoryAll"]!!
  val repeatRun: String get() = map["repeatRun"]!!
  val smartRecent: String get() = map["smartRecent"]!!
  val smartStarred: String get() = map["smartStarred"]!!
  val smartLarge: String get() = map["smartLarge"]!!
  val smartPdf: String get() = map["smartPdf"]!!
  val smartImages: String get() = map["smartImages"]!!
  val recycleBin: String get() = map["recycleBin"]!!
  val restore: String get() = map["restore"]!!
  val emptyBin: String get() = map["emptyBin"]!!
  val batchRename: String get() = map["batchRename"]!!
  val renamePattern: String get() = map["renamePattern"]!!
  val renamePreview: String get() = map["renamePreview"]!!
  val exportZip: String get() = map["exportZip"]!!
  val findDuplicates: String get() = map["findDuplicates"]!!
  val noDuplicates: String get() = map["noDuplicates"]!!
  val readerBookmarks: String get() = map["readerBookmarks"]!!
  val addBookmark: String get() = map["addBookmark"]!!
  val removeBookmark: String get() = map["removeBookmark"]!!
  val textReflow: String get() = map["textReflow"]!!
  val readingProgress: String get() = map["readingProgress"]!!
  val motionSetting: String get() = map["motionSetting"]!!
  val motionSystem: String get() = map["motionSystem"]!!
  val motionReduced: String get() = map["motionReduced"]!!
  val motionFull: String get() = map["motionFull"]!!
  val fontScale: String get() = map["fontScale"]!!
  val fontSmall: String get() = map["fontSmall"]!!
  val fontNormal: String get() = map["fontNormal"]!!
  val fontLarge: String get() = map["fontLarge"]!!
  val autoCleanup: String get() = map["autoCleanup"]!!
  val gesturesSetting: String get() = map["gesturesSetting"]!!
  val customAccent: String get() = map["customAccent"]!!
  val backupRestore: String get() = map["backupRestore"]!!
  val exportBackup: String get() = map["exportBackup"]!!
  val importBackup: String get() = map["importBackup"]!!
  val toolDefaults: String get() = map["toolDefaults"]!!
  val saveAsDefault: String get() = map["saveAsDefault"]!!
  val resetDefault: String get() = map["resetDefault"]!!
  val searchFilters: String get() = map["searchFilters"]!!
  val filterType: String get() = map["filterType"]!!
  val filterDate: String get() = map["filterDate"]!!
  val filterSize: String get() = map["filterSize"]!!
  val appLock: String get() = map["appLock"]!!
  val setPin: String get() = map["setPin"]!!
  val pinWrong: String get() = map["pinWrong"]!!
  val pinDigits: String get() = map["pinDigits"]!!
  val autoLock: String get() = map["autoLock"]!!
  val hidePreviews: String get() = map["hidePreviews"]!!
  val nightSchedule: String get() = map["nightSchedule"]!!
  val readingMode: String get() = map["readingMode"]!!
  val continuousPages: String get() = map["continuousPages"]!!
  val singlePage: String get() = map["singlePage"]!!
  val tags: String get() = map["tags"]!!
  val addTag: String get() = map["addTag"]!!
  val tagFilter: String get() = map["tagFilter"]!!
  val savedSearches: String get() = map["savedSearches"]!!
  val saveSearch: String get() = map["saveSearch"]!!
  val searchName: String get() = map["searchName"]!!
  val storageBreakdown: String get() = map["storageBreakdown"]!!
  val duplicateResolver: String get() = map["duplicateResolver"]!!
  val copyToFolder: String get() = map["copyToFolder"]!!
  val previewSheet: String get() = map["previewSheet"]!!
  val printSelected: String get() = map["printSelected"]!!
  val sortProfile: String get() = map["sortProfile"]!!
  val activityLog: String get() = map["activityLog"]!!
  val clearActivity: String get() = map["clearActivity"]!!
  val customAccentText: String get() = map["customAccentText"]!!
  val toolInfo: String get() = map["toolInfo"]!!
  val resetDefaults: String get() = map["resetDefaults"]!!
  val livePreview: String get() = map["livePreview"]!!
  val validateOptions: String get() = map["validateOptions"]!!
  val coachMarks: String get() = map["coachMarks"]!!
  val onboardingFiles: String get() = map["onboardingFiles"]!!
  val onboardingViewer: String get() = map["onboardingViewer"]!!
  val onboardingWorkflow: String get() = map["onboardingWorkflow"]!!
  val scanAppend: String get() = map["scanAppend"]!!
  val scanSession: String get() = map["scanSession"]!!
  val galleryReorder: String get() = map["galleryReorder"]!!
  val shareImport: String get() = map["shareImport"]!!
  val ocrLanguage: String get() = map["ocrLanguage"]!!
  val batchRecipe: String get() = map["batchRecipe"]!!
  val batchCancel: String get() = map["batchCancel"]!!
  val batchResume: String get() = map["batchResume"]!!
  val batchReportCsv: String get() = map["batchReportCsv"]!!
  val workflowVariables: String get() = map["workflowVariables"]!!
  val conditionalStep: String get() = map["conditionalStep"]!!
  val loopStep: String get() = map["loopStep"]!!
  val pageTransition: String get() = map["pageTransition"]!!
  val textSelection: String get() = map["textSelection"]!!
  val tapLinks: String get() = map["tapLinks"]!!
  val outlineReorder: String get() = map["outlineReorder"]!!
  val readingStats: String get() = map["readingStats"]!!
  val zoomPreset: String get() = map["zoomPreset"]!!
  val rotatePage: String get() = map["rotatePage"]!!
  val nightPerDoc: String get() = map["nightPerDoc"]!!
  val textLayerMissing: String get() = map["textLayerMissing"]!!

  val sortProfiles: String get() = map["sortProfiles"]!!
  val saveProfile: String get() = map["saveProfile"]!!
  val profileName: String get() = map["profileName"]!!
  val tagColors: String get() = map["tagColors"]!!
  val fileActivity: String get() = map["fileActivity"]!!
  val restoreAll: String get() = map["restoreAll"]!!
  val recipe: String get() = map["recipe"]!!
  val saveRecipe: String get() = map["saveRecipe"]!!
  val outputPattern: String get() = map["outputPattern"]!!
  val sourceFolder: String get() = map["sourceFolder"]!!
  val maxFiles: String get() = map["maxFiles"]!!
  val variables: String get() = map["variables"]!!
  val repeatStep: String get() = map["repeatStep"]!!
  val skipEmpty: String get() = map["skipEmpty"]!!
  val resumeBatch: String get() = map["resumeBatch"]!!
  val stopBatch: String get() = map["stopBatch"]!!
  val appendScan: String get() = map["appendScan"]!!
  val pinnedOrder: String get() = map["pinnedOrder"]!!
  val copyOptions: String get() = map["copyOptions"]!!
  val selectText: String get() = map["selectText"]!!
  val openLinks: String get() = map["openLinks"]!!
  val sessionStats: String get() = map["sessionStats"]!!
  val autoLockMinutes: String get() = map["autoLockMinutes"]!!

  val dryRun: String get() = map["dryRun"]!!
  val workflowName: String get() = map["workflowName"]!!
  val condition: String get() = map["condition"]!!
  val always: String get() = map["always"]!!
  val ifEmpty: String get() = map["ifEmpty"]!!
  val ifSizeBelow: String get() = map["ifSizeBelow"]!!
  val ifPageAbove: String get() = map["ifPageAbove"]!!
  val repeatTimes: String get() = map["repeatTimes"]!!
  val conditionValue: String get() = map["conditionValue"]!!
  val workflowIssues: String get() = map["workflowIssues"]!!
  val noWorkflows: String get() = map["noWorkflows"]!!
  val workflowSaved: String get() = map["workflowSaved"]!!
  val skipProcessed: String get() = map["skipProcessed"]!!
  val undoBatch: String get() = map["undoBatch"]!!

  val moveUp: String get() = map["moveUp"]!!
  val moveDown: String get() = map["moveDown"]!!

  val continueReading: String get() = map["continueReading"]!!
  val invalidNumber: String get() = map["invalidNumber"]!!
  val invalidPattern: String get() = map["invalidPattern"]!!
  val acceptsFiles: String get() = map["acceptsFiles"]!!
  val minimumFiles: String get() = map["minimumFiles"]!!

  val readingList: String get() = map["readingList"]!!
  val recentOutputs: String get() = map["recentOutputs"]!!
  val coachTip: String get() = map["coachTip"]!!
  val gridColumns: String get() = map["gridColumns"]!!
  val hiddenSections: String get() = map["hiddenSections"]!!
  val searchInside: String get() = map["searchInside"]!!
  val rebuildIndex: String get() = map["rebuildIndex"]!!
  val clearIndex: String get() = map["clearIndex"]!!
  val chooseSignature: String get() = map["chooseSignature"]!!
  val noSignatures: String get() = map["noSignatures"]!!
  val saveSignature: String get() = map["saveSignature"]!!
  val signatureName: String get() = map["signatureName"]!!

  val enterPin: String get() = map["enterPin"]!!

  val documentInfo: String get() = map["documentInfo"]!!
  val readerTheme: String get() = map["readerTheme"]!!
  val themeWhite: String get() = map["themeWhite"]!!
  val themePaper: String get() = map["themePaper"]!!
  val searchSettings: String get() = map["searchSettings"]!!

  val infoTitle: String get() = map["infoTitle"]!!
  val infoAuthor: String get() = map["infoAuthor"]!!
  val infoProducer: String get() = map["infoProducer"]!!
  val infoEncrypted: String get() = map["infoEncrypted"]!!
  val infoSize: String get() = map["infoSize"]!!

  val openAnother: String get() = map["openAnother"]!!

  val widgetEmpty: String get() = map["widgetEmpty"]!!

  val widgetLocked: String get() = map["widgetLocked"]!!

  val storageRequired: String get() = map["storageRequired"]!!

  val openSettings: String get() = map["openSettings"]!!

  val compareSideBySide: String get() = map["compareSideBySide"]!!

  val onboardingNext: String get() = map["onboardingNext"]!!
  val onboardingTrySample: String get() = map["onboardingTrySample"]!!
  val noResultsBody: String get() = map["noResultsBody"]!!

  val goodMorning: String get() = map["goodMorning"]!!
  val goodAfternoon: String get() = map["goodAfternoon"]!!
  val goodEvening: String get() = map["goodEvening"]!!
  val recentFolders: String get() = map["recentFolders"]!!
  val toolView: String get() = map["toolView"]!!
  val viewGrid: String get() = map["viewGrid"]!!
  val viewList: String get() = map["viewList"]!!

  val fillForm: String get() = map["fillForm"]!!
  val addNote: String get() = map["addNote"]!!

  val editedInMemory: String get() = map["editedInMemory"]!!

  val noFormFields: String get() = map["noFormFields"]!!

  val homeTab: String get() = map["homeTab"]!!

  val pickFilesAny: String get() = map["pickFilesAny"]!!

  val pinLocked: String get() = map["pinLocked"]!!

  val pinMismatch: String get() = map["pinMismatch"]!!
}

val En = Strings(mapOf(
  "pinMismatch" to "The PINs do not match.",
  "pinLocked" to "Too many attempts. Try again in a moment.",
  "pickFilesAny" to "Pick files",
  "homeTab" to "Home",
  "noFormFields" to "This PDF has no fillable form fields.",
  "editedInMemory" to "Edited. Use Save to keep a copy.",
  "fillForm" to "Fill form",
  "addNote" to "Add note",
  "goodMorning" to "Good morning",
  "goodAfternoon" to "Good afternoon",
  "goodEvening" to "Good evening",
  "recentFolders" to "Recent folders",
  "toolView" to "Tool layout",
  "viewGrid" to "Grid",
  "viewList" to "List",
  "onboardingNext" to "Next",
  "onboardingTrySample" to "Try a sample PDF",
  "noResultsBody" to "Saved files and tool results appear here.",
  "compareSideBySide" to "Compare side by side",
  "openSettings" to "Open settings",
  "storageRequired" to "Pedeef needs storage access to continue.",
  "widgetLocked" to "Locked",
  "widgetEmpty" to "No recent PDFs",
  "openAnother" to "Open another PDF",
  "infoTitle" to "Title",
  "infoAuthor" to "Author",
  "infoProducer" to "Producer",
  "infoEncrypted" to "Encrypted",
  "infoSize" to "Size",
  "documentInfo" to "Document info",
  "readerTheme" to "Reading background",
  "themeWhite" to "White",
  "themePaper" to "Paper",
  "searchSettings" to "Search settings",
  "enterPin" to "Enter PIN",
  "readingList" to "Reading list",
  "recentOutputs" to "Recent results",
  "coachTip" to "Tip: long press options to see examples, and use the overflow menu for more actions.",
  "gridColumns" to "Grid columns",
  "hiddenSections" to "Visible sections",
  "searchInside" to "Search inside documents",
  "rebuildIndex" to "Rebuild search index",
  "clearIndex" to "Clear search index",
  "chooseSignature" to "Choose a signature",
  "noSignatures" to "No saved signatures yet.",
  "saveSignature" to "Save signature",
  "signatureName" to "Signature name",
  "continueReading" to "Continue reading",
  "invalidNumber" to "Enter a valid number",
  "invalidPattern" to "Pattern is not valid",
  "acceptsFiles" to "Accepts",
  "minimumFiles" to "Minimum files",
  "moveUp" to "Move up",
  "moveDown" to "Move down",
  "dryRun" to "Dry run",
  "workflowName" to "Workflow name",
  "condition" to "Run this step when",
  "always" to "Always",
  "ifEmpty" to "Input is empty",
  "ifSizeBelow" to "Size is below",
  "ifPageAbove" to "Pages are above",
  "repeatTimes" to "Repeat times",
  "conditionValue" to "Threshold",
  "workflowIssues" to "Workflow problems",
  "noWorkflows" to "No saved workflows",
  "workflowSaved" to "Workflow saved",
  "skipProcessed" to "Skip processed",
  "undoBatch" to "Undo last batch",
  "sortProfiles" to "Sort profiles",
  "saveProfile" to "Save profile",
  "profileName" to "Profile name",
  "tagColors" to "Tag colors",
  "fileActivity" to "File activity",
  "restoreAll" to "Restore all",
  "recipe" to "Recipe",
  "saveRecipe" to "Save recipe",
  "outputPattern" to "Output pattern",
  "sourceFolder" to "Source folder",
  "maxFiles" to "Maximum files",
  "variables" to "Variables",
  "repeatStep" to "Repeat step",
  "skipEmpty" to "Skip when empty",
  "resumeBatch" to "Resume batch",
  "stopBatch" to "Stop batch",
  "appendScan" to "Append to PDF",
  "pinnedOrder" to "Reorder pinned",
  "copyOptions" to "Copy options",
  "selectText" to "Select text",
  "openLinks" to "Open links",
  "sessionStats" to "Session stats",
  "autoLockMinutes" to "Auto lock minutes",
  "back" to "Back",
  "save" to "Save",
  "share" to "Share",
  "open" to "Open",
  "delete" to "Delete",
  "rename" to "Rename",
  "cancel" to "Cancel",
  "done" to "Done",
  "ok" to "OK",
  "search" to "Search",
  "apply" to "Apply",
  "homeTagline" to "Every PDF tool you need, on your phone.",
  "pinned" to "Pinned",
  "allTools" to "All tools",
  "searchHint" to "Search tools",
  "noMatches" to "No tools match that search.",
  "pin" to "Pin",
  "unpin" to "Unpin",
  "scan" to "Scan",
  "files" to "Files",
  "settings" to "Settings",
  "onboardingTitle" to "Welcome to Pedeef",
  "onboardingBody" to "Every tool runs on your phone. No account, no network, no ads. Your documents never leave the device unless you share them yourself.",
  "onboardingStart" to "Get started",
  "recentFiles" to "Recent files",
  "secCapture" to "Capture",
  "secCombineSplit" to "Combine & split",
  "secArrange" to "Arrange pages",
  "secFillMarkup" to "Fill & mark up",
  "secProtectShrink" to "Protect & shrink",
  "secAutomate" to "Automate",
  "secNew" to "New",
  "preview" to "Preview",
  "resultReady" to "Result is ready",
  "pickFiles" to "Pick PDFs",
  "pickImages" to "Pick images",
  "runBusy" to "Working…",
  "savedTo" to "Saved",
  "shareFile" to "Share file",
  "tryAgain" to "Try again",
  "passwordPrompt" to "This PDF has a password.",
  "passwordWrong" to "Wrong password.",
  "unlock" to "Unlock",
  "batch" to "Batch",
  "openResult" to "Open",
  "viewerSearchHint" to "Search in document",
  "copyPageText" to "Copy page text",
  "pageTextCopied" to "Page text copied",
  "pageOf" to "of",
  "openElsewhere" to "Open in another app",
  "textNotFound" to "Text not found",
  "searchResults" to "matches",
  "prevMatch" to "Previous match",
  "nextMatch" to "Next match",
  "filesTitle" to "Files",
  "filesEmpty" to "Saved files will appear here.",
  "newFolder" to "New folder",
  "folderName" to "Folder name",
  "moveTo" to "Move to…",
  "exportTo" to "Export to…",
  "settingsTitle" to "Settings",
  "appearance" to "Appearance",
  "themeSystem" to "System",
  "themeLight" to "Light",
  "themeDark" to "Dark",
  "scheme" to "Color scheme",
  "schemeEmber" to "Ember",
  "schemeCherry" to "Black Cherry",
  "schemeArctic" to "Arctic Blue",
  "dynamicColor" to "Dynamic color",
  "dynamicColorHint" to "Use your wallpaper colors (Android 12+)",
  "nightMode" to "Night mode",
  "nightModeHint" to "Invert page colors for comfortable reading in the dark",
  "language" to "Language",
  "about" to "About",
  "versionLabel" to "Version",
  "privacyPolicy" to "Privacy policy",
  "openSource" to "Open source licenses",
  "clearAppData" to "Clear saved files",
  "clearAppDataConfirm" to "Delete every file Pedeef saved? This cannot be undone.",
  "appDataCleared" to "Saved files deleted",
  "clearCache" to "Clear cache",
  "cacheSize" to "Cache",
  "cacheCleared" to "Cache cleared",
  "scanFailed" to "Scan failed. Try the gallery import instead.",
  "playServicesMissing" to "The document scanner needs Google Play services. You can import images from the gallery instead.",
  "importImages" to "Import images",
  "makeSearchable" to "Make searchable (OCR)",
  "scanFilterColor" to "Color",
  "scanFilterGray" to "Grayscale",
  "scanFilterBw" to "Black & white",
  "scanFilterWhiteboard" to "Whiteboard",
  "scanSave" to "Save PDF",
  "scanEmpty" to "Add pages to scan or import first.",
  "buildingPdf" to "Building PDF…",
  "ocrInProgress" to "Reading text…",
  "genericError" to "Something went wrong. Try again.",
  "cannotOpenPdf" to "Could not open this PDF.",
  "fileTooLarge" to "This file is too large to process.",
  "storageAccessTitle" to "File access",
  "storageAccessBody" to "Pedeef stores your PDFs and scans in Download/Pedeef so you can find them.",
  "storageAccessButton" to "Allow file access",
  "storageAccessHint" to "You can find every file Pedeef saves in Download/Pedeef with your file manager.",
  "storageAccessDenied" to "Without access, files stay inside the app.",
  "savedToDownload" to "Download/Pedeef",
  "savedToApp" to "app storage",
  "saveToFiles" to "Save to files",
  "bookmarks" to "Bookmarks",
  "print" to "Print",
  "sortName" to "Name",
  "sortDate" to "Newest",
  "sortSize" to "Largest",
  "sortExt" to "Extension",
  "rotateAll" to "Rotate all",
  "savedNFiles" to "%1\$d files saved",
  "decryptNotice" to "Opened without password. Saved and shared copies are not password-protected.",
  "versionRow" to "Check for updates",
  "checkingUpdates" to "Checking…",
  "upToDate" to "You are on the latest version.",
  "updateAvailable" to "Version %1\$s is available.",
  "checkFailed" to "Could not check. Check your connection.",
  "sponsor" to "Sponsor",
  "sponsorBody" to "Pedeef is free and always will be. If it is useful to you, you can support the developer:",
  "developer" to "Developer",
  "viewOnGithub" to "View on GitHub",
  "pageThumbs" to "Page thumbnails",
  "fileOne" to "File",
  "fileMany" to "Files",
  "searchInFolder" to "Search in this folder",
  "reset" to "Reset",
  "color" to "Color",
  "pageName" to "Page",
  "speakPage" to "Read page aloud",
  "stopSpeech" to "Stop reading",
  "savePreset" to "Save preset",
  "loadPreset" to "Load preset",
  "presets" to "Presets",
  "batchRun" to "Run on folder",
  "batchSelect" to "Choose preset",
  "batchProgress" to "Progress",
  "batchDone" to "Batch complete",
  "star" to "Star",
  "unstar" to "Unstar",
  "selected" to "Selected",
  "selectAll" to "Select all",
  "quickActions" to "Quick actions",
  "searchHistory" to "Recent searches",
  "clearHistory" to "Clear history",
  "spread" to "Two pages",
  "thumbnails" to "All pages",
  "more" to "More",
  "clearSearch" to "Clear search",
  "offlineBadge" to "Offline, on device",
  "scanReady" to "Ready to scan",
  "scanProcessing" to "Processing scan",
  "keepControls" to "Keep controls visible",
  "progressPage" to "Page %1\$d of %2\$d",
  "pagePair" to "Pages %1\$d to %2\$d",
  "hideThumbs" to "Hide thumbnails",
  "positionHint" to "Enter a value from 0 to 100",
  "workflows" to "Workflows",
  "saveWorkflow" to "Save workflow",
  "loadWorkflow" to "Load workflow",
  "importJson" to "Import JSON",
  "exportJson" to "Export JSON",
  "deleteWorkflow" to "Delete workflow",
  "history" to "History",
  "clearHistoryAll" to "Clear history",
  "repeatRun" to "Repeat with same options",
  "smartRecent" to "Recent",
  "smartStarred" to "Starred",
  "smartLarge" to "Large files",
  "smartPdf" to "PDF files",
  "smartImages" to "Images",
  "recycleBin" to "Recycle bin",
  "restore" to "Restore",
  "emptyBin" to "Empty bin",
  "batchRename" to "Batch rename",
  "renamePattern" to "Name pattern",
  "renamePreview" to "Rename preview",
  "exportZip" to "Export selection to ZIP",
  "findDuplicates" to "Find duplicates",
  "noDuplicates" to "No duplicate files found.",
  "readerBookmarks" to "Reading bookmarks",
  "addBookmark" to "Add bookmark",
  "removeBookmark" to "Remove bookmark",
  "textReflow" to "Text view",
  "readingProgress" to "Reading progress",
  "motionSetting" to "Animation",
  "motionSystem" to "Follow system",
  "motionReduced" to "Reduced",
  "motionFull" to "Full",
  "fontScale" to "Text size",
  "fontSmall" to "Small",
  "fontNormal" to "Normal",
  "fontLarge" to "Large",
  "autoCleanup" to "Auto cleanup",
  "gesturesSetting" to "Page gestures",
  "customAccent" to "Custom accent",
  "backupRestore" to "Backup and restore",
  "exportBackup" to "Export backup",
  "importBackup" to "Import backup",
  "toolDefaults" to "Tool defaults",
  "saveAsDefault" to "Save as default",
  "resetDefault" to "Reset default",
  "searchFilters" to "Search filters",
  "filterType" to "File type",
  "filterDate" to "Date range",
  "filterSize" to "Size",
  "appLock" to "App lock",
  "setPin" to "Set PIN",
  "pinWrong" to "Wrong PIN",
  "pinDigits" to "Use 4 to 8 digits",
  "autoLock" to "Auto lock",
  "hidePreviews" to "Hide previews",
  "nightSchedule" to "Night schedule",
  "readingMode" to "Reading mode",
  "continuousPages" to "Continuous",
  "singlePage" to "One page",
  "tags" to "Tags",
  "addTag" to "Add tag",
  "tagFilter" to "Filter by tag",
  "savedSearches" to "Saved searches",
  "saveSearch" to "Save search",
  "searchName" to "Search name",
  "storageBreakdown" to "Storage breakdown",
  "duplicateResolver" to "Resolve duplicates",
  "copyToFolder" to "Copy to folder",
  "previewSheet" to "Quick preview",
  "printSelected" to "Print selected",
  "sortProfile" to "Sort profile",
  "activityLog" to "Activity log",
  "clearActivity" to "Clear activity",
  "customAccentText" to "Custom accent color",
  "toolInfo" to "About this tool",
  "resetDefaults" to "Reset defaults",
  "livePreview" to "Live preview",
  "validateOptions" to "Check options",
  "coachMarks" to "Show tips",
  "onboardingFiles" to "Files basics",
  "onboardingViewer" to "Viewer basics",
  "onboardingWorkflow" to "Workflow basics",
  "scanAppend" to "Append to PDF",
  "scanSession" to "Scan session",
  "galleryReorder" to "Reorder images",
  "shareImport" to "Import from share",
  "ocrLanguage" to "OCR language",
  "batchRecipe" to "Batch recipe",
  "batchCancel" to "Stop batch",
  "batchResume" to "Resume batch",
  "batchReportCsv" to "CSV report",
  "workflowVariables" to "Workflow variables",
  "conditionalStep" to "Conditional step",
  "loopStep" to "Repeat step",
  "pageTransition" to "Page transition",
  "textSelection" to "Select text",
  "tapLinks" to "Open links",
  "outlineReorder" to "Reorder bookmarks",
  "readingStats" to "Reading stats",
  "zoomPreset" to "Zoom preset",
  "rotatePage" to "Rotate page",
  "nightPerDoc" to "Night mode for this file",
  "textLayerMissing" to "Some pages have no text layer",
))

val Id = Strings(mapOf(
  "pinMismatch" to "PIN tidak sama.",
  "pinLocked" to "Terlalu banyak percobaan. Coba lagi sebentar.",
  "pickFilesAny" to "Pilih file",
  "homeTab" to "Beranda",
  "noFormFields" to "PDF ini tidak punya field form yang bisa diisi.",
  "editedInMemory" to "Diedit. Pakai Simpan untuk menyimpan salinan.",
  "fillForm" to "Isi form",
  "addNote" to "Tambah catatan",
  "goodMorning" to "Selamat pagi",
  "goodAfternoon" to "Selamat siang",
  "goodEvening" to "Selamat malam",
  "recentFolders" to "Folder terbaru",
  "toolView" to "Tata letak alat",
  "viewGrid" to "Grid",
  "viewList" to "Daftar",
  "onboardingNext" to "Lanjut",
  "onboardingTrySample" to "Coba PDF contoh",
  "noResultsBody" to "File tersimpan dan hasil alat muncul di sini.",
  "compareSideBySide" to "Bandingkan berdampingan",
  "openSettings" to "Buka pengaturan",
  "storageRequired" to "Pedeef membutuhkan akses penyimpanan untuk melanjutkan.",
  "widgetLocked" to "Terkunci",
  "widgetEmpty" to "Belum ada PDF terbaru",
  "openAnother" to "Buka PDF lain",
  "infoTitle" to "Judul",
  "infoAuthor" to "Penulis",
  "infoProducer" to "Produsen",
  "infoEncrypted" to "Terenkripsi",
  "infoSize" to "Ukuran",
  "documentInfo" to "Info dokumen",
  "readerTheme" to "Latar baca",
  "themeWhite" to "Putih",
  "themePaper" to "Kertas",
  "searchSettings" to "Cari pengaturan",
  "enterPin" to "Masukkan PIN",
  "readingList" to "Daftar bacaan",
  "recentOutputs" to "Hasil terbaru",
  "coachTip" to "Tip: opsi bisa diketuk untuk contoh, dan menu titik tiga berisi aksi lain.",
  "gridColumns" to "Kolom grid",
  "hiddenSections" to "Seksi yang tampil",
  "searchInside" to "Cari di dalam dokumen",
  "rebuildIndex" to "Bangun ulang indeks pencarian",
  "clearIndex" to "Hapus indeks pencarian",
  "chooseSignature" to "Pilih tanda tangan",
  "noSignatures" to "Belum ada tanda tangan tersimpan.",
  "saveSignature" to "Simpan tanda tangan",
  "signatureName" to "Nama tanda tangan",
  "continueReading" to "Lanjut baca",
  "invalidNumber" to "Masukkan angka yang valid",
  "invalidPattern" to "Pola tidak valid",
  "acceptsFiles" to "Menerima",
  "minimumFiles" to "Minimum file",
  "moveUp" to "Naikkan",
  "moveDown" to "Turunkan",
  "dryRun" to "Uji coba",
  "workflowName" to "Nama workflow",
  "condition" to "Jalankan langkah ini jika",
  "always" to "Selalu",
  "ifEmpty" to "Input kosong",
  "ifSizeBelow" to "Ukuran di bawah",
  "ifPageAbove" to "Halaman lebih dari",
  "repeatTimes" to "Jumlah pengulangan",
  "conditionValue" to "Ambang",
  "workflowIssues" to "Masalah workflow",
  "noWorkflows" to "Belum ada workflow tersimpan",
  "workflowSaved" to "Workflow tersimpan",
  "skipProcessed" to "Lewati yang sudah diproses",
  "undoBatch" to "Batalkan batch terakhir",
  "sortProfiles" to "Profil pengurutan",
  "saveProfile" to "Simpan profil",
  "profileName" to "Nama profil",
  "tagColors" to "Warna tag",
  "fileActivity" to "Aktivitas file",
  "restoreAll" to "Pulihkan semua",
  "recipe" to "Resep",
  "saveRecipe" to "Simpan resep",
  "outputPattern" to "Pola output",
  "sourceFolder" to "Folder sumber",
  "maxFiles" to "Jumlah file maksimal",
  "variables" to "Variabel",
  "repeatStep" to "Ulangi langkah",
  "skipEmpty" to "Lewati jika kosong",
  "resumeBatch" to "Lanjutkan batch",
  "stopBatch" to "Hentikan batch",
  "appendScan" to "Tambah ke PDF",
  "pinnedOrder" to "Susun sematan",
  "copyOptions" to "Salin opsi",
  "selectText" to "Pilih teks",
  "openLinks" to "Buka tautan",
  "sessionStats" to "Statistik sesi",
  "autoLockMinutes" to "Menit kunci otomatis",
  "back" to "Kembali",
  "save" to "Simpan",
  "share" to "Bagikan",
  "open" to "Buka",
  "delete" to "Hapus",
  "rename" to "Ganti nama",
  "cancel" to "Batal",
  "done" to "Selesai",
  "ok" to "OK",
  "search" to "Cari",
  "apply" to "Terapkan",
  "homeTagline" to "Semua alat PDF yang kamu butuhkan, di ponselmu.",
  "pinned" to "Disematkan",
  "allTools" to "Semua alat",
  "searchHint" to "Cari alat",
  "noMatches" to "Tidak ada alat yang cocok.",
  "pin" to "Sematkan",
  "unpin" to "Lepas sematan",
  "scan" to "Pindai",
  "files" to "File",
  "settings" to "Pengaturan",
  "onboardingTitle" to "Selamat datang di Pedeef",
  "onboardingBody" to "Semua alat berjalan di ponselmu. Tanpa akun, tanpa jaringan, tanpa iklan. Dokumenmu tidak pernah keluar dari perangkat kecuali kamu sendiri yang membagikannya.",
  "onboardingStart" to "Mulai",
  "recentFiles" to "File terbaru",
  "secCapture" to "Tangkap",
  "secCombineSplit" to "Gabung & pisah",
  "secArrange" to "Atur halaman",
  "secFillMarkup" to "Isi & tandai",
  "secProtectShrink" to "Lindungi & perkecil",
  "secAutomate" to "Otomatisasi",
  "secNew" to "Baru",
  "preview" to "Pratinjau",
  "resultReady" to "Hasil sudah siap",
  "pickFiles" to "Pilih PDF",
  "pickImages" to "Pilih gambar",
  "runBusy" to "Memproses…",
  "savedTo" to "Tersimpan",
  "shareFile" to "Bagikan file",
  "tryAgain" to "Coba lagi",
  "passwordPrompt" to "PDF ini memiliki kata sandi.",
  "passwordWrong" to "Kata sandi salah.",
  "unlock" to "Buka kunci",
  "batch" to "Batch",
  "openResult" to "Buka",
  "viewerSearchHint" to "Cari di dokumen",
  "copyPageText" to "Salin teks halaman",
  "pageTextCopied" to "Teks halaman tersalin",
  "pageOf" to "dari",
  "openElsewhere" to "Buka di aplikasi lain",
  "textNotFound" to "Teks tidak ditemukan",
  "searchResults" to "hasil",
  "prevMatch" to "Hasil sebelumnya",
  "nextMatch" to "Hasil berikutnya",
  "filesTitle" to "File",
  "filesEmpty" to "File yang tersimpan akan muncul di sini.",
  "newFolder" to "Folder baru",
  "folderName" to "Nama folder",
  "moveTo" to "Pindahkan ke…",
  "exportTo" to "Ekspor ke…",
  "settingsTitle" to "Pengaturan",
  "appearance" to "Tampilan",
  "themeSystem" to "Sistem",
  "themeLight" to "Terang",
  "themeDark" to "Gelap",
  "scheme" to "Skema warna",
  "schemeEmber" to "Ember",
  "schemeCherry" to "Black Cherry",
  "schemeArctic" to "Arctic Blue",
  "dynamicColor" to "Warna dinamis",
  "dynamicColorHint" to "Ikuti warna wallpaper (Android 12+)",
  "nightMode" to "Mode malam",
  "nightModeHint" to "Balikkan warna halaman agar nyaman membaca di tempat gelap",
  "language" to "Bahasa",
  "about" to "Tentang",
  "versionLabel" to "Versi",
  "privacyPolicy" to "Kebijakan privasi",
  "openSource" to "Lisensi sumber terbuka",
  "clearAppData" to "Hapus file tersimpan",
  "clearAppDataConfirm" to "Hapus semua file yang disimpan Pedeef? Tindakan ini tidak bisa dibatalkan.",
  "appDataCleared" to "File tersimpan dihapus",
  "clearCache" to "Hapus cache",
  "cacheSize" to "Cache",
  "cacheCleared" to "Cache dihapus",
  "scanFailed" to "Pemindaian gagal. Coba impor dari galeri.",
  "playServicesMissing" to "Pemindai dokumen membutuhkan Google Play services. Kamu bisa mengimpor gambar dari galeri.",
  "importImages" to "Impor gambar",
  "makeSearchable" to "Jadikan dapat dicari (OCR)",
  "scanFilterColor" to "Warna",
  "scanFilterGray" to "Skala abu",
  "scanFilterBw" to "Hitam putih",
  "scanFilterWhiteboard" to "Papan tulis",
  "scanSave" to "Simpan PDF",
  "scanEmpty" to "Tambahkan halaman untuk memindai atau mengimpor dulu.",
  "buildingPdf" to "Membuat PDF…",
  "ocrInProgress" to "Membaca teks…",
  "genericError" to "Terjadi kesalahan. Coba lagi.",
  "cannotOpenPdf" to "Tidak bisa membuka PDF ini.",
  "fileTooLarge" to "File ini terlalu besar untuk diproses.",
  "storageAccessTitle" to "Akses file",
  "storageAccessBody" to "Pedeef menyimpan PDF dan pindaianmu di Download/Pedeef supaya mudah ditemukan.",
  "storageAccessButton" to "Izinkan akses file",
  "storageAccessHint" to "Kamu bisa menemukan semua file yang disimpan Pedeef di Download/Pedeef lewat file manager.",
  "storageAccessDenied" to "Tanpa akses, file tersimpan di dalam aplikasi.",
  "savedToDownload" to "Download/Pedeef",
  "savedToApp" to "penyimpanan aplikasi",
  "saveToFiles" to "Simpan ke file",
  "bookmarks" to "Bookmark",
  "print" to "Cetak",
  "sortName" to "Nama",
  "sortDate" to "Terbaru",
  "sortSize" to "Terbesar",
  "sortExt" to "Ekstensi",
  "rotateAll" to "Putar semua",
  "savedNFiles" to "%1\$d file tersimpan",
  "decryptNotice" to "Dibuka tanpa sandi. Salinan yang disimpan dan dibagikan tidak dilindungi sandi.",
  "versionRow" to "Periksa pembaruan",
  "checkingUpdates" to "Memeriksa…",
  "upToDate" to "Kamu memakai versi terbaru.",
  "updateAvailable" to "Versi %1\$s tersedia.",
  "checkFailed" to "Tidak bisa memeriksa. Periksa koneksimu.",
  "sponsor" to "Sponsor",
  "sponsorBody" to "Pedeef gratis dan akan selalu gratis. Kalau kamu merasa terbantu, kamu bisa mendukung pengembangnya:",
  "developer" to "Pengembang",
  "viewOnGithub" to "Lihat di GitHub",
  "pageThumbs" to "Thumbnail halaman",
  "fileOne" to "File",
  "fileMany" to "File",
  "searchInFolder" to "Cari di folder ini",
  "reset" to "Atur ulang",
  "color" to "Warna",
  "pageName" to "Halaman",
  "speakPage" to "Bacakan halaman",
  "stopSpeech" to "Hentikan bacaan",
  "savePreset" to "Simpan preset",
  "loadPreset" to "Muat preset",
  "presets" to "Preset",
  "batchRun" to "Jalankan di folder",
  "batchSelect" to "Pilih preset",
  "batchProgress" to "Progres",
  "batchDone" to "Batch selesai",
  "star" to "Bintangi",
  "unstar" to "Hapus bintang",
  "selected" to "Dipilih",
  "selectAll" to "Pilih semua",
  "quickActions" to "Aksi cepat",
  "searchHistory" to "Pencarian terakhir",
  "clearHistory" to "Hapus riwayat",
  "spread" to "Dua halaman",
  "thumbnails" to "Semua halaman",
  "more" to "Lainnya",
  "clearSearch" to "Hapus pencarian",
  "offlineBadge" to "Offline, di perangkat",
  "scanReady" to "Siap memindai",
  "scanProcessing" to "Memproses pindaian",
  "keepControls" to "Tampilkan kontrol terus",
  "progressPage" to "Halaman %1\$d dari %2\$d",
  "pagePair" to "Halaman %1\$d sampai %2\$d",
  "hideThumbs" to "Sembunyikan thumbnail",
  "positionHint" to "Masukkan nilai 0 sampai 100",
  "workflows" to "Workflow",
  "saveWorkflow" to "Simpan workflow",
  "loadWorkflow" to "Muat workflow",
  "importJson" to "Impor JSON",
  "exportJson" to "Ekspor JSON",
  "deleteWorkflow" to "Hapus workflow",
  "history" to "Riwayat",
  "clearHistoryAll" to "Hapus riwayat",
  "repeatRun" to "Ulangi dengan opsi sama",
  "smartRecent" to "Terbaru",
  "smartStarred" to "Berbintang",
  "smartLarge" to "File besar",
  "smartPdf" to "File PDF",
  "smartImages" to "Gambar",
  "recycleBin" to "Tempat sampah",
  "restore" to "Pulihkan",
  "emptyBin" to "Kosongkan sampah",
  "batchRename" to "Ganti nama massal",
  "renamePattern" to "Pola nama",
  "renamePreview" to "Pratinjau nama",
  "exportZip" to "Ekspor pilihan ke ZIP",
  "findDuplicates" to "Cari duplikat",
  "noDuplicates" to "Tidak ada file duplikat.",
  "readerBookmarks" to "Bookmark baca",
  "addBookmark" to "Tambah bookmark",
  "removeBookmark" to "Hapus bookmark",
  "textReflow" to "Tampilan teks",
  "readingProgress" to "Progres baca",
  "motionSetting" to "Animasi",
  "motionSystem" to "Ikuti sistem",
  "motionReduced" to "Diperkecil",
  "motionFull" to "Penuh",
  "fontScale" to "Ukuran teks",
  "fontSmall" to "Kecil",
  "fontNormal" to "Normal",
  "fontLarge" to "Besar",
  "autoCleanup" to "Pembersihan otomatis",
  "gesturesSetting" to "Geser halaman",
  "customAccent" to "Aksen kustom",
  "backupRestore" to "Cadangan dan pemulihan",
  "exportBackup" to "Ekspor cadangan",
  "importBackup" to "Impor cadangan",
  "toolDefaults" to "Default alat",
  "saveAsDefault" to "Simpan sebagai default",
  "resetDefault" to "Atur ulang default",
  "searchFilters" to "Filter pencarian",
  "filterType" to "Jenis file",
  "filterDate" to "Rentang tanggal",
  "filterSize" to "Ukuran",
  "appLock" to "Kunci aplikasi",
  "setPin" to "Atur PIN",
  "pinWrong" to "PIN salah",
  "pinDigits" to "Gunakan 4 sampai 8 angka",
  "autoLock" to "Kunci otomatis",
  "hidePreviews" to "Sembunyikan pratinjau",
  "nightSchedule" to "Jadwal malam",
  "readingMode" to "Mode baca",
  "continuousPages" to "Berkesinambungan",
  "singlePage" to "Satu halaman",
  "tags" to "Tag",
  "addTag" to "Tambah tag",
  "tagFilter" to "Filter berdasarkan tag",
  "savedSearches" to "Pencarian tersimpan",
  "saveSearch" to "Simpan pencarian",
  "searchName" to "Nama pencarian",
  "storageBreakdown" to "Rincian penyimpanan",
  "duplicateResolver" to "Atasi duplikat",
  "copyToFolder" to "Salin ke folder",
  "previewSheet" to "Pratinjau cepat",
  "printSelected" to "Cetak pilihan",
  "sortProfile" to "Profil pengurutan",
  "activityLog" to "Log aktivitas",
  "clearActivity" to "Hapus aktivitas",
  "customAccentText" to "Warna aksen kustom",
  "toolInfo" to "Tentang alat ini",
  "resetDefaults" to "Atur ulang default",
  "livePreview" to "Pratinjau langsung",
  "validateOptions" to "Periksa opsi",
  "coachMarks" to "Tampilkan tips",
  "onboardingFiles" to "Dasar Files",
  "onboardingViewer" to "Dasar Viewer",
  "onboardingWorkflow" to "Dasar Workflow",
  "scanAppend" to "Tambah ke PDF",
  "scanSession" to "Sesi pindai",
  "galleryReorder" to "Susun ulang gambar",
  "shareImport" to "Impor dari bagikan",
  "ocrLanguage" to "Bahasa OCR",
  "batchRecipe" to "Resep batch",
  "batchCancel" to "Hentikan batch",
  "batchResume" to "Lanjutkan batch",
  "batchReportCsv" to "Laporan CSV",
  "workflowVariables" to "Variabel workflow",
  "conditionalStep" to "Langkah bersyarat",
  "loopStep" to "Ulangi langkah",
  "pageTransition" to "Transisi halaman",
  "textSelection" to "Pilih teks",
  "tapLinks" to "Buka tautan",
  "outlineReorder" to "Susun ulang bookmark",
  "readingStats" to "Statistik baca",
  "zoomPreset" to "Preset zoom",
  "rotatePage" to "Putar halaman",
  "nightPerDoc" to "Mode malam untuk file ini",
  "textLayerMissing" to "Beberapa halaman tidak punya lapisan teks",
))

val LocalPedeefStrings = staticCompositionLocalOf { En }

/** Same rule the app uses, also available outside composition (for example the widget). */
fun stringsFor(language: String, systemLocales: String): Strings = when (language) {
  "en" -> En
  "id" -> Id
  else -> if (systemLocales.contains("id") || systemLocales.contains("in")) Id else En
}