import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Application {
	private static final Scanner SCANNER = new Scanner(System.in);
	private static final String[] OPERATION_NAMES = new String[]
			{ "Добавить контакт", "Посмотреть контакты", "Найти контакт", "Удалить контакт", "Выйти" };
	
	private static final String SELECT_OPERATION = "\nВыберите номер операции:\n";
	private static final String SELECTED_OPERATION = "Вы выбрали операцию: '%s'%n%n";
	
	private static final String PRINT_NAME = "Введите имя: ";
	private static final String PRINT_PHONE = "Введите Номер телефона: ";
	
	private static final String INPUT_IS_NOT_INT = "Необходимо ввести число!";
	private static final String BAD_OPERATION_NUMBER = "Операции с номером '%s' не существует!";
	
	private static final String CHECK_NAME_ERROR = "Имя контакта введено неверно! Должно содержать только буквы!";
	private static final String CHECK_PHONE_ERROR = "Номер телефона введен неверно! Должен быть в формате +7XXXXXXXXXX!";
	
	private static final String ADD_CONTACT_ERROR = "Невозможно добавить контакт. Телефонная книга заполнена";
	private static final String ADD_CONTACT_SUCCESS = "Добавлен новый контакт: %s - %s%n";
	
	private static final String VIEW_CONTACTS_ERROR = "В книге нет контактов";
	private static final String VIEW_CONTACT_SUCCESS = "Контакт №%s: %s - %s%n";
	
	private static final String SEARCH_CONTACT_ERROR = "Не найден контакт с именем '%s'%n";
	private static final String SEARCH_CONTACT_SUCCESS = "Найден контакт: %s - %s%n";
	
	private static final String DELETE_CONTACT_SUCCESS = "Контакт с именем '%s' успешно удален";
	private static final Integer ARRAY_SIZE = 100;
	private static String[] NAMES = new String[ARRAY_SIZE];
	private static String[] PHONE_NUMBERS = new String[ARRAY_SIZE];
	private static int counter = 0;
	
	public static void main(String[] args) {
		int operation = 0;
		do {
			System.out.println(getMenu());
			
			try {
				operation = SCANNER.nextInt();
				if (operation < 1 || operation > OPERATION_NAMES.length) {
					System.out.printf(BAD_OPERATION_NUMBER, operation);
					continue;
				}
			} catch (InputMismatchException e) {
				System.out.println(INPUT_IS_NOT_INT);
				continue;
			} finally {
				SCANNER.nextLine(); //очищаем буфер
			}
			doOperation(operation);
		} while (operation != 5);
		
		SCANNER.close();
	}
	
	/**
	 * Получить меню
	 *
	 * @return Строка меню
	 */
	private static String getMenu() {
		StringBuilder menu = new StringBuilder(SELECT_OPERATION);
		for (int i = 1; i <= OPERATION_NAMES.length; i++) {
			menu.append(String.format("%s - %s%n", i, OPERATION_NAMES[i - 1]));
		}
		return menu.toString();
	}
	
	/**
	 * Выполнить выбранную операцию
	 *
	 * @param operation Номер операции
	 */
	private static void doOperation(int operation) {
		System.out.printf(SELECTED_OPERATION, OPERATION_NAMES[operation - 1]);
		switch (operation) {
			case 1:
				addContact();
				break;
			case 2:
				viewContacts();
				break;
			case 3:
				searchContact();
				break;
			case 4:
				deleteContact();
				break;
			
			default:
				break;
		}
	}
	
	/**
	 * Добавить новый контакт
	 */
	private static void addContact() {
		if (counter >= ARRAY_SIZE) {
			System.out.println(ADD_CONTACT_ERROR);
			return;
		}
		
		String name = getPrintName();
		String phoneNumber = getPrintPhone();
		
		int index = getArraySize();
		NAMES[index] = name;
		PHONE_NUMBERS[index] = phoneNumber;
		counter++;
		
		System.out.printf(ADD_CONTACT_SUCCESS, name, phoneNumber);
	}
	
	/**
	 * Вывести список контактов
	 *
	 */
	private static void viewContacts() {
		int contactsCount = getArraySize();
		
		if (contactsCount == 0) {
			System.out.println(VIEW_CONTACTS_ERROR);
			return;
		}
		
		for (int i = 0; i < contactsCount; i++) {
			System.out.printf(VIEW_CONTACT_SUCCESS, i + 1, NAMES[i], PHONE_NUMBERS[i]);
		}
	}
	
	/**
	 * Найти контакт по имени и вывести номер телефона
	 */
	private static void searchContact() {
		String name = getPrintName();
		
		int index = getContactIndexByName(name);
		if (index <= 0) {
			System.out.printf(SEARCH_CONTACT_ERROR, name);
		} else {
			System.out.printf(SEARCH_CONTACT_SUCCESS, NAMES[index], PHONE_NUMBERS[index]);
		}
	}
	
	/**
	 * Удалить контакт
	 */
	private static void deleteContact() {
		String name = getPrintName();
		
		int index = getContactIndexByName(name);
		if (index <= 0) {
			System.out.printf(SEARCH_CONTACT_ERROR, name);
		} else {
			NAMES = deleteElement(NAMES, index);
			PHONE_NUMBERS = deleteElement(PHONE_NUMBERS, index);
			counter--;
			
			System.out.printf(DELETE_CONTACT_SUCCESS, name);
		}
	}
	
	/**
	 * Удалить элемент из массива
	 *
	 * @param array Массив
	 * @param index Индекс удаляемого элемента
	 * @return Новый массив
	 */
	private static String[] deleteElement(String[] array, int index) {
		String[] temp = new String[10];
		System.arraycopy(array,0,temp,0,index);
		System.arraycopy(array, index + 1, temp, index, array.length - index - 1);
		
		return temp;
	}
	
	/**
	 * Получить Имя контакта с консоли и проверить его фармат
	 *
	 * @return Имя контакта
	 */
	private static String getPrintName() {
		String name = null;
		do {
			if (name != null) {
				System.out.println(CHECK_NAME_ERROR);
			}
			name = getStringFromConsole(PRINT_NAME);
		} while (!checkName(name));
		return name;
	}
	
	/**
	 * Проверить, что имя содержит только буквы (латиница/кириллица)
	 *
	 * @param name Имя контакта
	 * @return true/false
	 */
	private static boolean checkName(String name) {
		return Pattern.matches("^[a-zA-Zа-яА-Я]+$", name);
	}
	
	/**
	 * Получить Номер телефона с консоли и проверить его фармат
	 *
	 * @return Номер телефона
	 */
	private static String getPrintPhone() {
		String phone = null;
		do {
			if (phone != null) {
				System.out.println(CHECK_PHONE_ERROR);
			}
			phone = getStringFromConsole(PRINT_PHONE);
		} while (!checkPhone(phone));
		return phone;
	}
	
	/**
	 * Проверить, что номер телефона введен верно
	 *
	 * @param phone Номер телефона
	 * @return true/false
	 */
	private static boolean checkPhone(String phone) {
		return Pattern.matches("^\\+7\\d{10}$", phone);
	}
	
	/**
	 * Получить индекс контакта по имени
	 *
	 * @param name Имя контакта
	 * @return Индекс кантакта в массиве names
	 */
	private static int getContactIndexByName(String name) {
		for (int i = 0; i < getArraySize(); i++) {
			if (NAMES[i].equals(name)) {
				return i;
			}
		}
		return 0;
	}
	
	/**
	 * Считать строку из консоли
	 *
	 * @param hint Подсказка, какое значение ожидается
	 * @return Введенная в консоль строка
	 */
	private static String getStringFromConsole(String hint) {
		System.out.print(hint);
		return SCANNER.nextLine();
	}
	
	/**
	 * Получить реальный размер массива
	 *
	 * @return Количество элементов в массиве
	 */
	private static int getArraySize() {
		int size = 0;
		for (String s : Application.NAMES) {
			if (s != null) {
				size++;
			}
		}
		return size;
	}
}